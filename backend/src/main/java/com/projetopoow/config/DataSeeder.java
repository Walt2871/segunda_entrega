package com.projetopoow.config;

import com.projetopoow.model.evento.Evento;
import com.projetopoow.model.evento.EventoRepository;
import com.projetopoow.model.evento.StatusEvento;
import com.projetopoow.model.inscricao.Inscricao;
import com.projetopoow.model.inscricao.InscricaoRepository;
import com.projetopoow.model.usuario.TipoUsuario;
import com.projetopoow.model.usuario.Usuario;
import com.projetopoow.model.usuario.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Configuration
@Profile("dev")
public class DataSeeder {
    private static final Logger logger = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    @Transactional
    CommandLineRunner initDatabase(UsuarioRepository usuarioRepository,
                                   EventoRepository eventoRepository,
                                   InscricaoRepository inscricaoRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            if (usuarioRepository.count() > 0) {
                logger.info("O banco de dados de desenvolvimento já está populado. Ignorando o seeder.");
                return;
            }
            logger.info("Populando o banco de dados de desenvolvimento...");

            Usuario organizador = new Usuario();
            organizador.setNome("Ana Organizadora");
            organizador.setEmail("ana.org@wiseevent.com");

            organizador.setSenha(passwordEncoder.encode("senha123"));
            organizador.setTipo(TipoUsuario.ORGANIZADOR);

            Usuario participante1 = new Usuario();
            participante1.setNome("Bruno Participante");
            participante1.setEmail("bruno@gmail.com");

            participante1.setSenha(passwordEncoder.encode("senha456"));
            participante1.setTipo(TipoUsuario.PARTICIPANTE);

            Usuario participante2 = new Usuario();
            participante2.setNome("Carla Convidada");
            participante2.setEmail("carla@hotmail.com");

            participante2.setSenha(passwordEncoder.encode("senha789"));
            participante2.setTipo(TipoUsuario.PARTICIPANTE);

            organizador = usuarioRepository.save(organizador);
            participante1 = usuarioRepository.save(participante1);
            participante2 = usuarioRepository.save(participante2);

            logger.info("Usuários criados com senhas criptografadas.");

            Evento eventoSpring = new Evento();
            eventoSpring.setTitulo("Workshop de Spring Boot Avançado");
            eventoSpring.setDescricao("Tópicos avançados de Spring Boot.");
            eventoSpring.setDataInicio(LocalDateTime.now().plusDays(10).withHour(19).withMinute(0));
            eventoSpring.setDataFim(LocalDateTime.now().plusDays(10).withHour(22).withMinute(0));
            eventoSpring.setLimiteVagas(50);
            eventoSpring.setOrganizador(organizador);
            eventoSpring.setStatus(StatusEvento.ABERTO);

            Evento eventoAngular = new Evento();
            eventoAngular.setTitulo("Palestra: Novidades do Angular");
            eventoAngular.setDescricao("Conheça as novas features do Angular.");
            eventoAngular.setDataInicio(LocalDateTime.now().plusDays(20).withHour(10).withMinute(0));
            eventoAngular.setDataFim(LocalDateTime.now().plusDays(20).withHour(12).withMinute(0));
            eventoAngular.setLimiteVagas(100);
            eventoAngular.setOrganizador(organizador);
            eventoAngular.setStatus(StatusEvento.ABERTO);

            eventoSpring = eventoRepository.save(eventoSpring);
            eventoAngular = eventoRepository.save(eventoAngular);

            logger.info("Eventos criados: " + eventoSpring.getTitulo() + ", " + eventoAngular.getTitulo());

            Inscricao inscricao1 = new Inscricao(participante1, eventoSpring);

            Inscricao inscricao2 = new Inscricao(participante2, eventoSpring);

            inscricaoRepository.saveAll(List.of(inscricao1, inscricao2));

            logger.info("Inscrições criadas com sucesso!");
            logger.info(">>> Base de dados de desenvolvimento populada!");
        };
    }
}
