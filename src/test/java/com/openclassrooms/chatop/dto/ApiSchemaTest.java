package com.openclassrooms.chatop.dto;

import static org.assertj.core.api.Assertions.assertThat;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.media.Schema;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Vérifie que la documentation Swagger annonce les mêmes noms de propriétés que ceux renvoyés par l'API.
 */
class ApiSchemaTest {

    @Test
    void messageRequestIsDocumentedInSnakeCase() {
        assertThat(propertiesOf(MessageRequest.class)).containsOnly("rental_id", "user_id", "message");
    }

    @Test
    void userResponseIsDocumentedInSnakeCase() {
        assertThat(propertiesOf(UserResponse.class))
                .containsOnly("id", "name", "email", "created_at", "updated_at");
    }

    @Test
    void rentalResponseIsDocumentedInSnakeCase() {
        assertThat(propertiesOf(RentalResponse.class)).containsOnly("id", "name", "surface", "price", "picture",
                "description", "owner_id", "created_at", "updated_at");
    }

    private static Iterable<String> propertiesOf(Class<?> type) {
        Map<String, Schema> schemas = ModelConverters.getInstance().read(type);
        return schemas.get(type.getSimpleName()).getProperties().keySet();
    }
}
