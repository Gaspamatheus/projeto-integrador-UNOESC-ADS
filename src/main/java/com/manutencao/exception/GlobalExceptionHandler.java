package com.manutencao.exception;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Centraliza o tratamento de exceções de todos os controllers, garantindo que a API
 * sempre responda erros no mesmo formato JSON ({@link ErroResponse}) e com o status HTTP correto.
 *
 * <p>O {@code @ResponseStatus} de cada método também é lido pelo springdoc, que assim
 * documenta automaticamente as respostas 400, 404 e 409 no Swagger.</p>
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** Registro não encontrado: 404. */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ResponseEntity<ErroResponse> tratarNaoEncontrado(RecursoNaoEncontradoException ex,
                                                            HttpServletRequest request) {
        return montar(HttpStatus.NOT_FOUND, ex.getMessage(), request, List.of());
    }

    /** Login recusado: 401. */
    @ExceptionHandler(CredenciaisInvalidasException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    public ResponseEntity<ErroResponse> tratarCredenciais(CredenciaisInvalidasException ex,
                                                          HttpServletRequest request) {
        return montar(HttpStatus.UNAUTHORIZED, ex.getMessage(), request, List.of());
    }

    /** Conflito com regra de negócio ou com o estado atual dos dados: 409. */
    @ExceptionHandler(RegraNegocioException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<ErroResponse> tratarRegraNegocio(RegraNegocioException ex,
                                                           HttpServletRequest request) {
        return montar(HttpStatus.CONFLICT, ex.getMessage(), request, List.of());
    }

    /** Dados inválidos detectados pelo service: 400. */
    @ExceptionHandler(DadosInvalidosException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErroResponse> tratarDadosInvalidos(DadosInvalidosException ex,
                                                             HttpServletRequest request) {
        return montar(HttpStatus.BAD_REQUEST, ex.getMessage(), request, List.of());
    }

    /** Falha nas anotações de validação do DTO (@NotBlank, @Size...): 400 com a lista de campos. */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErroResponse> tratarValidacao(MethodArgumentNotValidException ex,
                                                        HttpServletRequest request) {
        List<ErroResponse.CampoInvalido> campos = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> new ErroResponse.CampoInvalido(fe.getField(), fe.getDefaultMessage()))
                .toList();
        return montar(HttpStatus.BAD_REQUEST, "Dados inválidos na requisição", request, campos);
    }

    /** JSON malformado ou com tipo errado (ex.: texto em campo numérico, enum inexistente): 400. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErroResponse> tratarJsonInvalido(HttpMessageNotReadableException ex,
                                                           HttpServletRequest request) {
        return montar(HttpStatus.BAD_REQUEST,
                "Corpo da requisição inválido ou malformado (verifique tipos, datas e valores de enum)",
                request, List.of());
    }

    /** Parâmetro de URL com tipo errado (ex.: /equipamentos/abc ou status inexistente): 400. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErroResponse> tratarParametroInvalido(MethodArgumentTypeMismatchException ex,
                                                                HttpServletRequest request) {
        String msg = "Valor inválido para o parâmetro '" + ex.getName() + "'";
        return montar(HttpStatus.BAD_REQUEST, msg, request, List.of());
    }

    /** Parâmetro obrigatório da query string ausente (ex.: datas do relatório): 400. */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ResponseEntity<ErroResponse> tratarParametroAusente(MissingServletRequestParameterException ex,
                                                               HttpServletRequest request) {
        String msg = "O parâmetro '" + ex.getParameterName() + "' é obrigatório";
        return montar(HttpStatus.BAD_REQUEST, msg, request, List.of());
    }

    /** Restrição do banco violada (unique, FK) que escapou das validações do service: 409. */
    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ResponseEntity<ErroResponse> tratarIntegridade(DataIntegrityViolationException ex,
                                                          HttpServletRequest request) {
        return montar(HttpStatus.CONFLICT,
                "Operação viola uma restrição do banco de dados (registro duplicado ou em uso)",
                request, List.of());
    }

    private ResponseEntity<ErroResponse> montar(HttpStatus status, String mensagem,
                                                HttpServletRequest request,
                                                List<ErroResponse.CampoInvalido> campos) {
        ErroResponse corpo = new ErroResponse(LocalDateTime.now(), status.value(),
                status.getReasonPhrase(), mensagem, request.getRequestURI(), campos);
        return ResponseEntity.status(status).body(corpo);
    }
}
