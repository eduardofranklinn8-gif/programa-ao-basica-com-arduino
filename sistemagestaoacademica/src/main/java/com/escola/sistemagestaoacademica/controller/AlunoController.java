package com.escola.sistemagestaoacademica.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.escola.sistemagestaoacademica.model.Aluno;
import com.escola.sistemagestaoacademica.model.Curso;
import com.escola.sistemagestaoacademica.repository.AlunoRepository;
import com.escola.sistemagestaoacademica.repository.CursoRepository;

@RestController
@RequestMapping("/api/alunos")
public class AlunoController {

    private final AlunoRepository alunoRepository;
    private final CursoRepository cursoRepository;

    public AlunoController(AlunoRepository alunoRepository, CursoRepository cursoRepository) {
        this.alunoRepository = alunoRepository;
        this.cursoRepository = cursoRepository;
    }

    @PostMapping
    public ResponseEntity<?> matricularAluno(@RequestBody Aluno aluno) {
        // valida se veio curso e id
        if (aluno.getCurso() == null || aluno.getCurso().getId() == null) {
            return ResponseEntity.badRequest().body("Informe o curso com o campo { \"curso\": { \"id\": ... } }");
        }

        Long cursoId = aluno.getCurso().getId();
        Curso curso = cursoRepository.findById(cursoId).orElse(null);
        if (curso == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Curso não encontrado: id=" + cursoId);
        }

        aluno.setCurso(curso);

        Aluno novoAluno = alunoRepository.save(aluno);
        return ResponseEntity.status(HttpStatus.CREATED).body(novoAluno);
    }

    @GetMapping
    public List<Aluno> listarAlunos() {
        return alunoRepository.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Aluno> buscarAlunoPorId(@PathVariable Long id) {
        return alunoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> atualizarAluno(@PathVariable Long id, @RequestBody Aluno dadosAtualizados) {
        return alunoRepository.findById(id)
                .map(aluno -> {
                    aluno.setNome(dadosAtualizados.getNome());
                    aluno.setEmail(dadosAtualizados.getEmail());
                    // Se quiser permitir trocar curso, você pode implementar depois.
                    Aluno atualizado = alunoRepository.save(aluno);
                    return ResponseEntity.ok(atualizado);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removerAluno(@PathVariable Long id) {
        if (!alunoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        alunoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
