package io.github.johnniemattos.petshopcrm.erro;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

/**
 * Converte exceções em respostas de erro padronizadas (RFC 9457, "Problem Details").
 *
 * <p>Corpo da resposta: {@code type}, {@code title}, {@code status}, {@code detail},
 * {@code instance} e, em erros de validação, a lista {@code erros} com campo e mensagem.
 *
 * <p>Mensagens e logs não incluem dados pessoais (CPF, telefone, endereço).
 */
@RestControllerAdvice
public class TratadorDeErros {

    private static final Logger log = LoggerFactory.getLogger(TratadorDeErros.class);

    /** Erro de validação de um campo da requisição. */
    public record ErroDeCampo(String campo, String mensagem) {
    }

    /** 400: campos que não atendem às anotações de validação (@NotBlank, @Size, @Pattern...). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail tratarDadosInvalidos(MethodArgumentNotValidException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "Um ou mais campos estão inválidos.");
        problema.setTitle("Dados inválidos");

        List<ErroDeCampo> erros = ex.getBindingResult().getFieldErrors().stream()
                .map(erro -> new ErroDeCampo(erro.getField(), erro.getDefaultMessage()))
                .toList();
        problema.setProperty("erros", erros);
        return problema;
    }

    /** 400: corpo ausente ou JSON malformado. */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ProblemDetail tratarCorpoInvalido(HttpMessageNotReadableException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.BAD_REQUEST, "O corpo da requisição está ausente ou não é um JSON válido.");
        problema.setTitle("Requisição inválida");
        return problema;
    }

    /** 400: regra de negócio verificada no serviço (ex.: desconto maior que o valor do item). */
    @ExceptionHandler(RequisicaoInvalidaException.class)
    public ProblemDetail tratarRequisicaoInvalida(RequisicaoInvalidaException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, ex.getMessage());
        problema.setTitle("Requisição inválida");
        return problema;
    }

    /** 401: login recusado. */
    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ProblemDetail tratarCredenciaisInvalidas(CredenciaisInvalidasException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.UNAUTHORIZED, ex.getMessage());
        problema.setTitle("Acesso não autorizado");
        return problema;
    }

    /** 404: recurso inexistente. */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ProblemDetail tratarNaoEncontrado(RecursoNaoEncontradoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problema.setTitle("Recurso não encontrado");
        return problema;
    }

    /** 409: conflito identificado pela aplicação (ex.: CPF já cadastrado). */
    @ExceptionHandler(ConflitoException.class)
    public ProblemDetail tratarConflito(ConflitoException ex) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, ex.getMessage());
        problema.setTitle("Conflito");
        return problema;
    }

    /**
     * 409: restrição do banco violada (UNIQUE, CHECK, chave estrangeira) sem tratamento
     * específico na aplicação. Proteção final, ex.: dois cadastros simultâneos com o mesmo CPF.
     * O detalhe técnico não é registrado no log, pois pode conter dados pessoais.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ProblemDetail tratarViolacaoDeIntegridade(DataIntegrityViolationException ex) {
        log.warn("Restrição do banco de dados violada ({}).", ex.getClass().getSimpleName());
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(
                HttpStatus.CONFLICT, "A operação viola uma regra de integridade dos dados.");
        problema.setTitle("Conflito");
        return problema;
    }
}
