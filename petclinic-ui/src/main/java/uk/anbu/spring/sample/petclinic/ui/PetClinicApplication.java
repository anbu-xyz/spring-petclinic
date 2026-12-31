package uk.anbu.spring.sample.petclinic.ui;

import gg.jte.ContentType;
import gg.jte.TemplateEngine;
import gg.jte.resolve.DirectoryCodeResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ImportRuntimeHints;
import uk.anbu.spring.sample.petclinic.service.PetClinicServiceFacade;
import uk.anbu.spring.sample.petclinic.lib.DefaultGlobalUtcClock;

import javax.sql.DataSource;
import java.nio.file.Path;

@SpringBootApplication
@ImportRuntimeHints(PetClinicRuntimeHints.class)
public class PetClinicApplication {

	public static void main(String[] args) {
		SpringApplication.run(PetClinicApplication.class, args);
	}

	@Bean
	PetClinicServiceFacade petClinicService(DataSource dataSource) {
		return PetClinicServiceFacade.create(dataSource, new DefaultGlobalUtcClock());
	}

	/**
	 * Replaces the JTE starter's development-mode engine. The starter splits the template
	 * location on "/" and so loses the leading slash of an absolute path on Linux and macOS,
	 * leaving every page blank.
	 */
	@Bean
	@ConditionalOnProperty(name = "gg.jte.developmentMode", havingValue = "true")
	TemplateEngine jteTemplateEngine(@Value("${gg.jte.templateLocation}") Path templateLocation) {
		return TemplateEngine.create(new DirectoryCodeResolver(templateLocation), Path.of("jte-classes"),
			ContentType.Html, getClass().getClassLoader());
	}
}
