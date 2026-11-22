package backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;

@Configuration 
public class SwaggerConfig {

        /**  
     * Bean que define la información general de la API.  
     * Se muestra en la parte superior de Swagger UI.  
     */

        @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Minesweeper Neon API")
                        .description("API pública del juego Minesweeper – registro, verificación, partidas, clasificación, etc.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Jorge")
                                .email("jorge@example.com"))
                );
    }

}
