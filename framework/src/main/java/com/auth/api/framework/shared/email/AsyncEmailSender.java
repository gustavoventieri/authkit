package com.auth.api.framework.shared.email;

import com.auth.api.core.shared.email.EmailMessage;
import com.auth.api.core.shared.email.EmailPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.task.TaskRejectedException;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.concurrent.Executor;

/**
 * Envia em segundo plano, por cima do provedor ativo (SMTP ou Resend): a requisição não espera o envio.
 * Isso também iguala o tempo de resposta quando um e-mail só sai se a conta existe (ex.: esqueci a senha),
 * sem revelar quem tem cadastro. Falhas ficam no log; os códigos podem ser reenviados pelo usuário.
 */
public class AsyncEmailSender implements EmailPort, AutoCloseable {

    private static final Logger log = LoggerFactory.getLogger(AsyncEmailSender.class);

    private final EmailPort delegate;
    private final Executor executor;
    private final ThreadPoolTaskExecutor ownedExecutor;

    public AsyncEmailSender(EmailPort delegate) {
        this(delegate, newExecutor());
    }

    AsyncEmailSender(EmailPort delegate, Executor executor) {
        this.delegate = delegate;
        this.executor = executor;
        this.ownedExecutor = executor instanceof ThreadPoolTaskExecutor pool ? pool : null;
    }

    private static ThreadPoolTaskExecutor newExecutor() {
        ThreadPoolTaskExecutor pool = new ThreadPoolTaskExecutor();
        pool.setThreadNamePrefix("email-");
        pool.setCorePoolSize(2);
        pool.setMaxPoolSize(4);
        pool.setQueueCapacity(500);
        // No desligamento, termina os e-mails já na fila antes de sair
        pool.setWaitForTasksToCompleteOnShutdown(true);
        pool.setAwaitTerminationSeconds(30);
        pool.initialize();
        return pool;
    }

    EmailPort delegate() {
        return delegate;
    }

    @Override
    public void send(EmailMessage message) {
        // Dentro de uma transação, só envia depois do commit (em rollback, nada sai)
        if (TransactionSynchronizationManager.isSynchronizationActive()) {
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit() {
                    submit(message);
                }
            });
            return;
        }
        submit(message);
    }

    private void submit(EmailMessage message) {
        try {
            executor.execute(() -> deliver(message));
        } catch (TaskRejectedException exception) {
            log.error("Email queue is full; \"{}\" to {} was not sent", message.subject(), mask(message.recipient()));
        }
    }

    private void deliver(EmailMessage message) {
        try {
            delegate.send(message);
        } catch (RuntimeException exception) {
            log.error("Failed to send \"{}\" to {}", message.subject(), mask(message.recipient()), exception);
        }
    }

    /** j***@example.com: o suficiente para investigar sem guardar o e-mail inteiro no log. */
    static String mask(String email) {
        int at = email.indexOf('@');
        return at <= 0 ? "***" : email.charAt(0) + "***" + email.substring(at);
    }

    @Override
    public void close() {
        if (ownedExecutor != null) ownedExecutor.shutdown();
    }
}
