package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.ProfessorRequest;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.model.Professor;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.TurmaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;
    private final TurmaRepository turmaRepository;
    private final UsuarioService usuarioService;
    private final PasswordEncoder passwordEncoder;

    public ProfessorService(ProfessorRepository professorRepository, TurmaRepository turmaRepository,
                            UsuarioService usuarioService, PasswordEncoder passwordEncoder) {
        this.professorRepository = professorRepository;
        this.turmaRepository = turmaRepository;
        this.usuarioService = usuarioService;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Professor> listar() {
        return professorRepository.findAllByOrderByNome();
    }

    public Professor buscar(String id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Professor nao encontrado"));
    }

    public Professor criar(ProfessorRequest dados) {
        String login = dados.login().trim().toLowerCase();
        usuarioService.validarLoginLivre(login);

        Professor professor = new Professor();
        professor.setNome(dados.nome().trim());
        professor.setLogin(login);
        professor.setSenha(passwordEncoder.encode(dados.senha()));
        return professorRepository.save(professor);
    }

    public void excluir(String id) {
        Professor professor = buscar(id);
        if (turmaRepository.existsByProfessorId(id)) {
            throw new RegraNegocioException("O professor tem turmas em algum curriculo e nao pode ser excluido");
        }
        professorRepository.delete(professor);
    }
}
