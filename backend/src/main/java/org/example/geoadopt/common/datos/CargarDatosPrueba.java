package org.example.geoadopt.common.datos;

import java.sql.Connection;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.support.EncodedResource;
import org.springframework.jdbc.datasource.init.ScriptUtils;
import org.springframework.stereotype.Component;

@Component
@Profile("seed")
public class CargarDatosPrueba implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(CargarDatosPrueba.class);

    private final DataSource dataSource;
    private final ConfigurableApplicationContext contexto;

    public CargarDatosPrueba(DataSource dataSource, ConfigurableApplicationContext contexto) {
        this.dataSource = dataSource;
        this.contexto = contexto;
    }

    @Override
    public void run(String... args) throws Exception {
        try (Connection conexion = dataSource.getConnection()) {
            for (String archivo : new String[] {"schema.sql", "datos_prueba.sql"}) {
                ScriptUtils.executeSqlScript(conexion,
                        new EncodedResource(new FileSystemResource("../database/" + archivo), "UTF-8"));
            }
        }
        log.info("Datos de prueba cargados");
        System.exit(SpringApplication.exit(contexto));
    }
}
