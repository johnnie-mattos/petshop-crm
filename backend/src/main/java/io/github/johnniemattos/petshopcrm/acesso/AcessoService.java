package io.github.johnniemattos.petshopcrm.acesso;

import io.github.johnniemattos.petshopcrm.erro.ConflitoException;
import io.github.johnniemattos.petshopcrm.erro.CredenciaisInvalidasException;
import io.github.johnniemattos.petshopcrm.erro.RecursoNaoEncontradoException;
import io.github.johnniemattos.petshopcrm.funcionario.Funcionario;
import io.github.johnniemattos.petshopcrm.funcionario.FuncionarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de acesso ao sistema.
 *
 * <ul>
 *   <li>Somente funcionários ativos entram.</li>
 *   <li>No primeiro acesso, o próprio funcionário cria a senha; depois disso, ela só pode ser
 *       recriada se {@code senha_hash} for apagado no banco.</li>
 *   <li>O banco guarda apenas o hash da senha (BCrypt).</li>
 * </ul>
 */
@Service
public class AcessoService {

    private final FuncionarioRepository funcionarioRepository;
    private final PasswordEncoder codificadorDeSenha;

    public AcessoService(FuncionarioRepository funcionarioRepository, PasswordEncoder codificadorDeSenha) {
        this.funcionarioRepository = funcionarioRepository;
        this.codificadorDeSenha = codificadorDeSenha;
    }

    /** Funcionários que podem entrar no sistema, em ordem alfabética. */
    @Transactional(readOnly = true)
    public List<FuncionarioDeAcessoResponse> listarFuncionarios() {
        return funcionarioRepository.findByAtivoTrueOrderByNomeAsc().stream()
                .map(FuncionarioDeAcessoResponse::de)
                .toList();
    }

    /** Cria a senha de um funcionário que ainda não possui uma. */
    @Transactional
    public FuncionarioLogado criarSenha(Long funcionarioId, String senha) {
        Funcionario funcionario = funcionarioRepository.findById(funcionarioId)
                .filter(Funcionario::isAtivo)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Funcionário " + funcionarioId + " não encontrado."));
        if (funcionario.temSenha()) {
            throw new ConflitoException("Este funcionário já criou uma senha.");
        }
        funcionario.setSenhaHash(codificadorDeSenha.encode(senha));
        return FuncionarioLogado.de(funcionario);
    }

    /** Confere a senha. A resposta é a mesma para qualquer motivo de recusa. */
    @Transactional(readOnly = true)
    public FuncionarioLogado entrar(Long funcionarioId, String senha) {
        return funcionarioRepository.findById(funcionarioId)
                .filter(Funcionario::isAtivo)
                .filter(Funcionario::temSenha)
                .filter(funcionario -> codificadorDeSenha.matches(senha, funcionario.getSenhaHash()))
                .map(FuncionarioLogado::de)
                .orElseThrow(() -> new CredenciaisInvalidasException("Senha incorreta."));
    }
}
