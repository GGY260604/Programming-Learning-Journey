package my.utm.notes;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Root entry point for the Spring Web MVC & Thymeleaf Executable Notes app.
 *
 * @SpringBootApplication enables:
 * 1. @SpringBootConfiguration (marks this class as a source of bean definitions)
 * 2. @EnableAutoConfiguration (auto-configures Tomcat, DispatcherServlet, Thymeleaf, etc.)
 * 3. @ComponentScan (scans my.utm.notes and all c01..c07 subpackages for beans)
 */
@SpringBootApplication
public class NotesApplication {

	public static void main(String[] args) {
		// Boots the ApplicationContext, starts embedded Tomcat, and registers DispatcherServlet
		SpringApplication.run(NotesApplication.class, args);
	}

	/**
	 * Maps "/" directly to templates/index.html (Master Table of Contents)
	 * without needing a separate controller class.
	 */
	@Bean
	WebMvcConfigurer homeViewConfigurer() {
		return new WebMvcConfigurer() {
			@Override
			public void addViewControllers(ViewControllerRegistry registry) {
				registry.addViewController("/").setViewName("index");
			}
		};
	}

}
