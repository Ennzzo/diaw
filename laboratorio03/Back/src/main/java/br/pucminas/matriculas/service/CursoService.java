package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.CursoRequest;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Curso;
import br.pucminas.matriculas.repository.AlunoRepository;
import br.pucminas.matriculas.repository.CursoRepository;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CursoService {

    private final CursoRepository cursoRepository;
    private final DisciplinaRepository disciplinaRepository;
    private final AlunoRepository alunoRepository;

    public CursoService(CursoRepository cursoRepository, DisciplinaRepository disciplinaRepository,
                        AlunoRepository alunoRepository) {
        this.cursoRepository = cursoRepository;
        this.disciplinaRepository = disciplinaRepository;
        this.alunoRepository = alunoRepository;
    }

    public List<Curso> listar() {
        return cursoRepository.findAll(Sort.by("nome"));
    }

    public Curso buscar(String id) {
        return cursoRepository.findById(id).orElseThrow(() -> new NaoEncontradoException("Curso não encontrado"));
    }

    public Curso criar(CursoRequest dados) {
        Curso curso = new Curso();
        preencher(curso, dados);
        return cursoRepository.save(curso);
    }

    public Curso atualizar(String id, CursoRequest dados) {
        Curso curso = buscar(id);
        preencher(curso, dados);
        return cursoRepository.save(curso);
    }

    public void excluir(String id) {
        Curso curso = buscar(id);
        if (disciplinaRepository.existsByCursoId(id) || alunoRepository.existsByCursoId(id)) {
            throw new RegraNegocioException("O curso tem disciplinas ou alunos e não pode ser excluído");
        }
        cursoRepository.delete(curso);
    }

    private void preencher(Curso curso, CursoRequest dados) {
        curso.setNome(dados.nome().trim());
        curso.setCreditos(dados.creditos());
    }
}
