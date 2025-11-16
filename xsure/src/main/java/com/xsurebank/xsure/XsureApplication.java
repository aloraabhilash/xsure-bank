package com.xsurebank.xsure;

import io.swagger.v3.oas.annotations.ExternalDocumentation;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
// Customizing the Swagger (OpenAPI) API documentation.
@OpenAPIDefinition(
	info = @Info(
			title = "XSure Bank Application",
			version = "v1.0",
			contact = @Contact(
					name = "John Doe",
					email = "jDoe@gmail.com",
					url = "xsure.com"
			),
			license = @License(
					name = "Xsure Ltd.",
					url = "xsure.com"
			)
	),

	externalDocs = 	@ExternalDocumentation(
			description = "XSure Bank App Documentation",
			url = "xsure.com"
	)
)
public class XsureApplication {

	public static void main(String[] args) {
		SpringApplication.run(XsureApplication.class, args);
	}

}
