package school.sptech.vastiny_projeto.Config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.file.Path;

/** Serve as fotos gravadas em `<uploads.dir>` no endereço /uploads/** (liberado sem token no SecurityConfig). */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final String pastaUploads;

    public WebConfig(@Value("${uploads.dir:./uploads}") String uploadsDir) {
        this.pastaUploads = Path.of(uploadsDir).toAbsolutePath().normalize().toUri().toString();
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(this.pastaUploads.endsWith("/") ? this.pastaUploads : this.pastaUploads + "/");
    }
}
