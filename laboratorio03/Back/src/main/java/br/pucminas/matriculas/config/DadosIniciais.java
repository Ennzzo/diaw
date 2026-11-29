package br.pucminas.matriculas.config;

import br.pucminas.matriculas.model.Secretaria;
import br.pucminas.matriculas.repository.SecretariaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

// cria o usuario da secretaria na primeira vez que a API sobe
@Component
public class DadosIniciais implements CommandLineRunner {

    private final SecretariaRepository secretariaRepository;
    private final PasswordEncoder passwordEncoder;

    public DadosIniciais(SecretariaRepository secretariaRepository, PasswordEncoder passwordEncoder) {
        this.secretariaRepository = secretariaRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (secretariaRepository.count() > 0) {
            return;
        }

        Secretaria secretaria = new Secretaria();
        secretaria.setNome("Secretaria Academica");
        secretaria.setLogin("secretaria");
        secretaria.setSenha(passwordEncoder.encode("1234"));
        secretariaRepository.save(secretaria);
    }
}
