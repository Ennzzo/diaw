package br.pucminas.matriculas.service;

import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Usuario;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.ProfessorRepository;
import br.pucminas.matriculas.repository.SecretariaRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

// cada perfil fica numa colecao do MongoDB, entao o login procura nas tres
@Service
public class UsuarioService {

    private final SecretariaRepository secretariaRepository;
    private final ProfessorRepository professorRepository;
    private final AlunoRepository alunoRepository;

    public UsuarioService(SecretariaRepository secretariaRepository, ProfessorRepository professorRepository,
                          AlunoRepository alunoRepository) {
        this.secretariaRepository = secretariaRepository;
        this.professorRepository = professorRepository;
        this.alunoRepository = alunoRepository;
    }

    public Optional<Usuario> buscarPorLogin(String login) {
        Optional<Usuario> usuario = secretariaRepository.findByLogin(login).map(u -> u);
        if (usuario.isEmpty()) {
            usuario = professorRepository.findByLogin(login).map(u -> u);
        }
        if (usuario.isEmpty()) {
            usuario = alunoRepository.findByLogin(login).map(u -> u);
        }
        return usuario;
    }

    public void validarLoginLivre(String login) {
        if (secretariaRepository.existsByLogin(login) || professorRepository.existsByLogin(login)
                || alunoRepository.existsByLogin(login)) {
            throw new RegraNegocioException("Ja existe um usuario com o login " + login);
        }
    }
}
