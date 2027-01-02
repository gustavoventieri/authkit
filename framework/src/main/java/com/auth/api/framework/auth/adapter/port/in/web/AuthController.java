package com.auth.api.framework.auth.adapter.port.in.web;

import com.auth.api.core.auth.application.dto.response.MfaChallengeResponse;
import com.auth.api.core.auth.application.port.in.sign.SignInUseCase;
// import com.auth.api.core.auth.application.port.in.sign.SignUpUseCase;
// import com.auth.api.core.auth.application.port.in.emailVerification.ResendEmailVerificationCodeUseCase;
// import com.auth.api.core.auth.application.port.in.emailVerification.VerifyEmailVerificationTokenUseCase;
// import com.auth.api.framework.auth.adapter.dto.EmailVerificationRequestValidator;
// import com.auth.api.framework.auth.adapter.dto.ResendVerificationCodeRequestValidator;
import com.auth.api.framework.auth.adapter.dto.SignInRequestValidator;
// import com.auth.api.framework.auth.adapter.dto.SignUpRequestValidator;
import com.auth.api.framework.auth.adapter.dto.response.MfaChallengeResponseDTO;
import com.auth.api.framework.shared.dto.response.ControllerResponseDTO;
import com.auth.api.framework.shared.handler.dto.ErrorResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@Tag(name = "Authentication Controller")
public class AuthController {

    private final SignInUseCase signInUseCase;
    // Cadastro público desativado (ver o fim da classe)
    // private final SignUpUseCase signUpUseCase;
    // private final VerifyEmailVerificationTokenUseCase verifyEmailVerificationTokenUseCase;
    // private final ResendEmailVerificationCodeUseCase resendEmailVerificationCodeUseCase;

    public AuthController(SignInUseCase signInUseCase) {
        this.signInUseCase = signInUseCase;
    }

    @PostMapping("/sign-in")
    @Operation(
            summary = "Sign in (step 1 of 2)",
            description = "Validate email and password. No session is created: the response carries an mfaToken "
                    + "and a status telling the next step (MFA_SETUP_REQUIRED or MFA_REQUIRED)."
    )
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Password valid, MFA challenge issued"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Email not verified",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Invalid credentials",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(
                                    implementation = ErrorResponse.class
                            )
                    )
            )
    })
    public ResponseEntity<ControllerResponseDTO<MfaChallengeResponseDTO>> signIn(
            @Valid @RequestBody SignInRequestValidator request
    ) {

        MfaChallengeResponse response = signInUseCase.execute(
                request.email(),
                request.password()
        );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(new ControllerResponseDTO<>(
                        "MFA required to complete sign in",
                        MfaChallengeResponseDTO.from(response)
                ));
    }

    // Cadastro público desativado: as contas são criadas por um admin em POST /admin/users.
    // Sign up, verificação do e-mail e reenvio do código ficam comentados para reativar se precisar.

    // @PostMapping("/sign-up")
    // @Operation(
    //         summary = "Sign Up",
    //         description = "Create a user and send a verification code."
    // )
    // @ApiResponses({
    //         @ApiResponse(
    //                 responseCode = "201",
    //                 description = "User created and OTP sent"
    //         ),
    //         @ApiResponse(
    //                 responseCode = "400",
    //                 description = "Email already registered",
    //                 content = @Content(
    //                         mediaType = "application/json",
    //                         schema = @Schema(
    //                                 implementation = ErrorResponse.class
    //                         )
    //                 )
    //         )
    // })
    // public ResponseEntity<ControllerResponseDTO<String>> signup(
    //         @Valid @RequestBody SignUpRequestValidator request
    // ) {

    //     String message = signUpUseCase.execute(
    //             request.name(),
    //             request.email(),
    //             request.password()
    //     );

    //     return ResponseEntity
    //             .status(HttpStatus.CREATED)
    //             .body(new ControllerResponseDTO<>(
    //                     message,
    //                     null
    //             ));
    // }

    // @PostMapping("/verify-email")
    // @Operation(
    //         summary = "Verify email",
    //         description = "Verify the user's email. No session is created: the response carries an mfaToken "
    //                 + "with status MFA_SETUP_REQUIRED so the user can link an authenticator app."
    // )
    // @ApiResponses({
    //         @ApiResponse(
    //                 responseCode = "200",
    //                 description = "Email verified, MFA setup challenge issued"
    //         ),
    //         @ApiResponse(
    //                 responseCode = "400",
    //                 description = "Verification code invalid, expired or already used",
    //                 content = @Content(
    //                         mediaType = "application/json",
    //                         schema = @Schema(
    //                                 implementation = ErrorResponse.class
    //                         )
    //                 )
    //         )
    // })
    // public ResponseEntity<ControllerResponseDTO<MfaChallengeResponseDTO>> verifyEmail(
    //         @Valid @RequestBody EmailVerificationRequestValidator request
    // ) {

    //     MfaChallengeResponse response =
    //             verifyEmailVerificationTokenUseCase.execute(
    //                     request.codeOtp(),
    //                     request.email()
    //             );

    //     return ResponseEntity
    //             .status(HttpStatus.OK)
    //             .body(new ControllerResponseDTO<>(
    //                     "Email verified successfully. Set up MFA to continue",
    //                     MfaChallengeResponseDTO.from(response)
    //             ));
    // }

    // @PostMapping("/verify-email/resend")
    // @Operation(
    //         summary = "Resend verification code",
    //         description = "Sends a new verification code to an account that is not verified yet. The previous "
    //                 + "code stops working. The response is the same whether the email exists or not."
    // )
    // @ApiResponse(responseCode = "200", description = "Request accepted")
    // public ResponseEntity<ControllerResponseDTO<String>> resendVerificationCode(
    //         @Valid @RequestBody ResendVerificationCodeRequestValidator request
    // ) {
    //     String message = resendEmailVerificationCodeUseCase.execute(request.email());

    //     return ResponseEntity.ok(new ControllerResponseDTO<>(message, null));
    // }
}
