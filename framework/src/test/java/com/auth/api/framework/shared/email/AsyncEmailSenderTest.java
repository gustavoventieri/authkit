package com.auth.api.framework.shared.email;

import com.auth.api.core.shared.email.EmailMessage;
import com.auth.api.core.shared.email.EmailPort;
import com.auth.api.core.shared.email.EmailSendException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

class AsyncEmailSenderTest {

    private static final EmailMessage MESSAGE = new EmailMessage("jane@example.com", "Verify your account", "<p>1</p>");

    private final List<EmailMessage> sent = new CopyOnWriteArrayList<>();
    private final EmailPort recording = sent::add;

    @AfterEach
    void clearSynchronization() {
        if (TransactionSynchronizationManager.isSynchronizationActive()) TransactionSynchronizationManager.clearSynchronization();
    }

    @Test
    void returnsBeforeTheProviderFinishes() throws Exception {
        CountDownLatch release = new CountDownLatch(1);
        CountDownLatch delivered = new CountDownLatch(1);
        EmailPort slow = message -> {
            await(release);
            delivered.countDown();
        };

        try (AsyncEmailSender sender = new AsyncEmailSender(slow)) {
            long start = System.nanoTime();
            sender.send(MESSAGE);
            assertThat(TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start)).isLessThan(200);

            release.countDown();
            assertThat(delivered.await(5, TimeUnit.SECONDS)).isTrue();
        }
    }

    @Test
    void providerFailureIsLoggedInsteadOfThrown() {
        EmailPort failing = message -> {
            throw new EmailSendException("Resend is down", new RuntimeException());
        };
        AsyncEmailSender sender = new AsyncEmailSender(failing, Runnable::run);

        assertThatCode(() -> sender.send(MESSAGE)).doesNotThrowAnyException();
    }

    @Test
    void insideATransactionSendsOnlyAfterCommit() {
        AsyncEmailSender sender = new AsyncEmailSender(recording, Runnable::run);
        TransactionSynchronizationManager.initSynchronization();

        sender.send(MESSAGE);
        assertThat(sent).isEmpty();

        TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
        assertThat(sent).containsExactly(MESSAGE);
    }

    @Test
    void rolledBackTransactionSendsNothing() {
        AsyncEmailSender sender = new AsyncEmailSender(recording, Runnable::run);
        TransactionSynchronizationManager.initSynchronization();

        sender.send(MESSAGE);
        TransactionSynchronizationManager.getSynchronizations()
                .forEach(sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));

        assertThat(sent).isEmpty();
    }

    @Test
    void logsOnlyAMaskedRecipient() {
        assertThat(AsyncEmailSender.mask("jane@example.com")).isEqualTo("j***@example.com");
        assertThat(AsyncEmailSender.mask("invalid")).isEqualTo("***");
    }

    private static void await(CountDownLatch latch) {
        try {
            latch.await(5, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }
}
