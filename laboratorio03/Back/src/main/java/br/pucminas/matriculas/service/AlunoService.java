package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.AlunoRequest;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Aluno;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.MatriculaRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;
    private final MatriculaRepository matriculaRepository;
    private final UsuarioService usuarioService;
    private final CursoService cursoService;
    private final PasswordEncoder passwordEncoder;

    public AlunoService(AlunoRepository alunoRepository, MatriculaRepository matriculaRepository,
                        UsuarioService usuarioService, CursoService cursoService, PasswordEncoder passwordEncoder) {
        this.alunoRepository = alunoRepository;
        this.matriculaRepository = matriculaRepository;
        this.usuarioService = usuarioService;
        this.cursoService = cursoService;
        this.passwordEncoder = passwordEncoder;
    }

    public List<Aluno> listar() {
        return alunoRepository.findAllByOrderByNome();
    }

    public Aluno buscar(String id) {
        return alunoRepository.findById(id).orElseThrow(() -> new NaoEncontradoException("Aluno não encontrado"));
    }

    public Aluno criar(AlunoRequest dados) {
        String login = dados.login().trim().toLowerCase();
        usuarioService.validarLoginLivre(login);
        if (alunoRepository.existsByMatricula(dados.matricula().trim())) {
            throw new RegraNegocioException("Já existe um aluno com a matrícula " + dados.matricula());
        }
        cursoService.buscar(dados.cursoId());

        Aluno aluno = new Aluno();
        aluno.setNome(dados.nome().trim());
        aluno.setLogin(login);
        aluno.setSenha(passwordEncoder.encode(dados.senha()));
        aluno.setMatricula(dados.matricula().trim());
        aluno.setCursoId(dados.cursoId());
        return alunoRepository.save(aluno);
    }

    public void excluir(String id) {
        Aluno aluno = buscar(id);
        if (matriculaRepository.existsByAlunoId(id)) {
            throw new RegraNegocioException("O aluno já tem matrículas e não pode ser excluído");
        }
        alunoRepository.delete(aluno);
    }
}
