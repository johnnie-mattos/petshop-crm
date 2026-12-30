package io.github.johnniemattos.petshopcrm.acesso;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Endpoints de acesso ao sistema.
 *
 * <ul>
 *   <li>{@code GET /acesso/funcionarios}: funcionários exibidos na tela de entrada (público).</li>
 *   <li>{@code POST /acesso/primeiro-acesso}: cria a senha e inicia a sessão (público; 409 se já houver senha).</li>
 *   <li>{@code POST /acesso/entrar}: confere a senha e inicia a sessão (público; 401 se recusada).</li>
 *   <li>{@code POST /acesso/sair}: encerra a sessão (público).</li>
 *   <li>{@code GET /acesso/eu}: funcionário da sessão atual (401 sem login).</li>
 * </ul>
 */
@RestController
@RequestMapping("/acesso")
public class AcessoController {

    private final AcessoService acessoService;
    private final SecurityContextRepository repositorioDaSessao;

    public AcessoController(AcessoService acessoService, SecurityContextRepository repositorioDaSessao) {
        this.acessoService = acessoService;
        this.repositorioDaSessao = repositorioDaSessao;
    }

    @GetMapping("/funcionarios")
    public List<FuncionarioDeAcessoResponse> listarFuncionarios() {
        return acessoService.listarFuncionarios();
    }

    @PostMapping("/primeiro-acesso")
    public FuncionarioLogado criarSenha(@RequestBody @Valid AcessoRequest dados,
                                        HttpServletRequest requisicao, HttpServletResponse resposta) {
        FuncionarioLogado funcionario = acessoService.criarSenha(dados.funcionarioId(), dados.senha());
        iniciarSessao(funcionario, requisicao, resposta);
        return funcionario;
    }

    @PostMapping("/entrar")
    public FuncionarioLogado entrar(@RequestBody @Valid AcessoRequest dados,
                                    HttpServletRequest requisicao, HttpServletResponse resposta) {
        FuncionarioLogado funcionario = acessoService.entrar(dados.funcionarioId(), dados.senha());
        iniciarSessao(funcionario, requisicao, resposta);
        return funcionario;
    }

    @PostMapping("/sair")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void sair(HttpServletRequest requisicao) {
        encerrarSessao(requisicao);
        SecurityContextHolder.clearContext();
    }

    @GetMapping("/eu")
    public FuncionarioLogado funcionarioAtual(@AuthenticationPrincipal FuncionarioLogado funcionario) {
        return funcionario;
    }

    /**
     * Inicia uma sessão nova a cada login: o identificador anterior deixa de valer
     * (proteção contra fixação de sessão) e a duração é contada a partir deste momento.
     */
    private void iniciarSessao(FuncionarioLogado funcionario,
                               HttpServletRequest requisicao, HttpServletResponse resposta) {
        encerrarSessao(requisicao);
        SecurityContext contexto = SecurityContextHolder.createEmptyContext();
        contexto.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(funcionario, null, List.of()));
        SecurityContextHolder.setContext(contexto);
        repositorioDaSessao.saveContext(contexto, requisicao, resposta);
    }

    private void encerrarSessao(HttpServletRequest requisicao) {
        HttpSession sessao = requisicao.getSession(false);
        if (sessao != null) {
            sessao.invalidate();
        }
    }
}
