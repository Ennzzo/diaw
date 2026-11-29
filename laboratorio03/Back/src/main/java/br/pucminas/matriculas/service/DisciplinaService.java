package br.pucminas.matriculas.service;

import br.pucminas.matriculas.dto.DisciplinaRequest;
import br.pucminas.matriculas.exception.NaoEncontradoException;
import br.pucminas.matriculas.exception.RegraNegocioException;
import br.pucminas.matriculas.model.Disciplina;
import br.pucminas.matriculas.repository.DisciplinaRepository;
import br.pucminas.matriculas.repository.TurmaRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DisciplinaService {

    private final DisciplinaRepository disciplinaRepository;
    private final TurmaRepository turmaRepository;
    private final CursoService cursoService;

    public DisciplinaService(DisciplinaRepository disciplinaRepository, TurmaRepository turmaRepository,
                             CursoService cursoService) {
        this.disciplinaRepository = disciplinaRepository;
        this.turmaRepository = turmaRepository;
        this.cursoService = cursoService;
    }

    public List<Disciplina> listar(String cursoId) {
        if (cursoId == null) {
            return disciplinaRepository.findAllByOrderByCodigo();
        }
        return disciplinaRepository.findByCursoIdOrderByCodigo(cursoId);
    }

    public Disciplina buscar(String id) {
        return disciplinaRepository.findById(id)
                .orElseThrow(() -> new NaoEncontradoException("Disciplina não encontrada"));
    }

    public Disciplina criar(DisciplinaRequest dados) {
        String codigo = dados.codigo().trim().toUpperCase();
        if (disciplinaRepository.existsByCodigo(codigo)) {
            throw new RegraNegocioException("Já existe uma disciplina com o código " + codigo);
        }
        Disciplina disciplina = new Disciplina();
        disciplina.setCodigo(codigo);
        preencher(disciplina, dados);
        return disciplinaRepository.save(disciplina);
    }

    public Disciplina atualizar(String id, DisciplinaRequest dados) {
        Disciplina disciplina = buscar(id);
        String codigo = dados.codigo().trim().toUpperCase();
        if (!codigo.equals(disciplina.getCodigo()) && disciplinaRepository.existsByCodigo(codigo)) {
            throw new RegraNegocioException("Já existe uma disciplina com o código " + codigo);
        }
        disciplina.setCodigo(codigo);
        preencher(disciplina, dados);
        return disciplinaRepository.save(disciplina);
    }

    public void excluir(String id) {
        Disciplina disciplina = buscar(id);
        if (turmaRepository.existsByDisciplinaId(id)) {
            throw new RegraNegocioException("A disciplina já foi oferecida em um currículo e não pode ser excluída");
        }
        disciplinaRepository.delete(disciplina);
    }

    private void preencher(Disciplina disciplina, DisciplinaRequest dados) {
        cursoService.buscar(dados.cursoId());
        disciplina.setNome(dados.nome().trim());
        disciplina.setCreditos(dados.creditos());
        disciplina.setCursoId(dados.cursoId());
    }
}
