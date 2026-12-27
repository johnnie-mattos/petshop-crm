package io.github.johnniemattos.petshopcrm.funcionario;

import io.github.johnniemattos.petshopcrm.erro.RecursoNaoEncontradoException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Regras de negócio do cadastro de funcionários.
 */
@Service
public class FuncionarioService {

    private final FuncionarioRepository funcionarioRepository;

    public FuncionarioService(FuncionarioRepository funcionarioRepository) {
        this.funcionarioRepository = funcionarioRepository;
    }

    @Transactional
    public FuncionarioResponse cadastrar(FuncionarioRequest dados) {
        Funcionario funcionario = new Funcionario(dados.nome());
        funcionario.setCargo(dados.cargo());

        Funcionario salvo = funcionarioRepository.save(funcionario);
        return FuncionarioResponse.de(salvo);
    }

    @Transactional(readOnly = true)
    public List<FuncionarioResponse> listar() {
        return funcionarioRepository.findAll().stream()
                .map(FuncionarioResponse::de)
                .toList();
    }

    @Transactional(readOnly = true)
    public FuncionarioResponse buscarPorId(Long id) {
        return funcionarioRepository.findById(id)
                .map(FuncionarioResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Funcionário " + id + " não encontrado."));
    }
}
