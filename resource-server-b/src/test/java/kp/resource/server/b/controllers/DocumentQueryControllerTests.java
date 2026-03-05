package kp.resource.server.b.controllers;

import kp.resource.server.services.DocumentService;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.graphql.test.autoconfigure.tester.AutoConfigureHttpGraphQlTester;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.graphql.execution.ErrorType;
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.graphql.test.tester.WebGraphQlTester;
import org.springframework.security.test.context.support.WithMockUser;

import java.lang.invoke.MethodHandles;

import static kp.resource.server.Constants.*;
import static kp.resource.server.b.controllers.TestConstants.FORBIDDEN_ERROR_CHECKER;
import static kp.resource.server.b.controllers.TestConstants.TEST_DOCUMENT;
import static org.assertj.core.api.Assertions.assertThat;

/**
 * Tests for the {@link DocumentQueryController}.
 */
@SpringBootTest
@AutoConfigureHttpGraphQlTester
class DocumentQueryControllerTests {
    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass().getName());
    private final WebGraphQlTester webGraphQlTester;

    /**
     * Parameterized constructor.
     *
     * @param webGraphQlTester the {@link WebGraphQlTester} instance
     */
    DocumentQueryControllerTests(@Autowired WebGraphQlTester webGraphQlTester) {
        this.webGraphQlTester = webGraphQlTester;
        DocumentService.addDocumentForTesting(TEST_DOCUMENT.id(), TEST_DOCUMENT);
    }

    /**
     * Tests querying an official document with permitted classification level.
     */
    @Test
    @WithMockUser(roles = LEVEL_OFFICIAL)
    @DisplayName("🟩 should query official document")
    void shouldQueryOfficialDocument() {
        // GIVEN
        final GraphQlTester.Request<?> request = webGraphQlTester
                .documentName("queryDocumentClassificationLevelOfficial");
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.path("queryDocument[0].officialInformation")
                .entity(String.class).isEqualTo(TEST_DOCUMENT.officialInformation());
        logger.info("shouldQueryOfficialDocument():");
    }

    /**
     * Tests querying a restricted document with permitted classification level.
     */
    @Test
    @WithMockUser(roles = {LEVEL_OFFICIAL, LEVEL_RESTRICTED})
    @DisplayName("🟩 should query restricted document")
    void shouldQueryRestrictedDocument() {
        // GIVEN
        final GraphQlTester.Request<?> request = webGraphQlTester
                .documentName("queryDocumentClassificationLevelRestricted");
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.path("queryDocument[0].officialInformation")
                .entity(String.class).isEqualTo(TEST_DOCUMENT.officialInformation());
        response.path("queryDocument[0].restrictedInformation")
                .entity(String.class).isEqualTo(TEST_DOCUMENT.restrictedInformation());
        logger.info("shouldQueryRestrictedDocument():");
    }

    /**
     * Tests querying a confidential document with permitted classification level.
     */
    @Test
    @WithMockUser(roles = {LEVEL_OFFICIAL, LEVEL_RESTRICTED, LEVEL_CONFIDENTIAL})
    @DisplayName("🟩 should query confidential document")
    void shouldQueryConfidentialDocument() {
        // GIVEN
        final GraphQlTester.Request<?> request = webGraphQlTester
                .documentName("queryDocumentClassificationLevelConfidential");
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.path("queryDocument[0].officialInformation")
                .entity(String.class).isEqualTo(TEST_DOCUMENT.officialInformation());
        response.path("queryDocument[0].restrictedInformation")
                .entity(String.class).isEqualTo(TEST_DOCUMENT.restrictedInformation());
        response.path("queryDocument[0].confidentialInformation")
                .entity(String.class).isEqualTo(TEST_DOCUMENT.confidentialInformation());
        logger.info("shouldQueryConfidentialDocument():");
    }

    /**
     * Tests querying a secret document with permitted classification level.
     */
    @Test
    @WithMockUser(roles = {LEVEL_OFFICIAL, LEVEL_RESTRICTED, LEVEL_CONFIDENTIAL, LEVEL_SECRET})
    @DisplayName("🟩 should query secret document")
    void shouldQuerySecretDocument() {
        // GIVEN
        final GraphQlTester.Request<?> request = webGraphQlTester
                .documentName("queryDocumentClassificationLevelSecret");
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.path("queryDocument[0].officialInformation")
                .entity(String.class).isEqualTo(TEST_DOCUMENT.officialInformation());
        response.path("queryDocument[0].restrictedInformation")
                .entity(String.class).isEqualTo(TEST_DOCUMENT.restrictedInformation());
        response.path("queryDocument[0].confidentialInformation")
                .entity(String.class).isEqualTo(TEST_DOCUMENT.confidentialInformation());
        response.path("queryDocument[0].secretInformation")
                .entity(String.class).isEqualTo(TEST_DOCUMENT.secretInformation());
        logger.info("shouldQuerySecretDocument():");
    }

    /**
     * Tests that restricted document cannot be queried with official classification level.
     */
    // switch off Sonarqube rule 'tests should be grouped in a single Parameterized'
    @SuppressWarnings("java:S5976")
    @Test
    @WithMockUser(roles = {LEVEL_OFFICIAL})
    @DisplayName("🟥 should not query restricted document with official classification level")
    void shouldNotQueryRestrictedDocumentWithOfficialClassificationLevel() {
        // GIVEN
        final GraphQlTester.Request<?> request = webGraphQlTester
                .documentName("queryDocumentClassificationLevelRestricted");
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.errors().satisfy(FORBIDDEN_ERROR_CHECKER);
        response.errors().satisfy(errors ->
                Assertions.assertThat(errors.getFirst().getPath())
                        .isEqualTo("queryDocument[0].restrictedInformation")
        );
        logger.info("shouldNotQueryRestrictedDocumentWithOfficialClassificationLevel():");
    }

    /**
     * Tests that confidential document cannot be queried with restricted classification level.
     */
    // switch off Sonarqube rule 'tests should be grouped in a single Parameterized'
    @SuppressWarnings("java:S5976")
    @Test
    @WithMockUser(roles = {LEVEL_OFFICIAL, LEVEL_RESTRICTED})
    @DisplayName("🟥 should not query confidential document with restricted classification level")
    void shouldNotQueryConfidentialDocumentWithRestrictedClassificationLevel() {
        // GIVEN
        final GraphQlTester.Request<?> request = webGraphQlTester
                .documentName("queryDocumentClassificationLevelConfidential");
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.errors().satisfy(FORBIDDEN_ERROR_CHECKER);
        response.errors().satisfy(errors ->
                Assertions.assertThat(errors.getFirst().getPath())
                        .isEqualTo("queryDocument[0].confidentialInformation")
        );
        logger.info("shouldNotQueryConfidentialDocumentWithRestrictedClassificationLevel():");
    }

    /**
     * Tests that secret document cannot be queried with confidential classification level.
     */
    // switch off Sonarqube rule 'tests should be grouped in a single Parameterized'
    @SuppressWarnings("java:S5976")
    @Test
    @WithMockUser(roles = {LEVEL_OFFICIAL, LEVEL_RESTRICTED, LEVEL_CONFIDENTIAL})
    @DisplayName("🟥 should not query secret document with confidential classification level")
    void shouldNotQuerySecretDocumentWithConfidentialClassificationLevel() {
        // GIVEN
        final GraphQlTester.Request<?> request = webGraphQlTester
                .documentName("queryDocumentClassificationLevelSecret");
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.errors().satisfy(FORBIDDEN_ERROR_CHECKER);
        response.errors().satisfy(errors ->
                Assertions.assertThat(errors.getFirst().getPath())
                        .isEqualTo("queryDocument[0].secretInformation")
        );
        logger.info("shouldNotQuerySecretDocumentWithConfidentialClassificationLevel():");
    }

    /**
     * Tests that the document cannot be queried when not authorized.
     *
     * @param classificationLevel the classification level
     */
    @ParameterizedTest
    @CsvSource({"Official", "Restricted", "Confidential", "Secret"})
    @DisplayName("🟥 should not query document when unauthorized")
    void shouldNotQueryDocumentWhenUnauthorized(String classificationLevel) {
        // GIVEN
        final GraphQlTester.Request<?> request = webGraphQlTester
                .documentName("queryDocumentClassificationLevel" + classificationLevel);
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.errors().satisfy(errors ->
                assertThat(errors).isNotEmpty().allSatisfy(error ->
                        assertThat(error.getErrorType()).isEqualTo(ErrorType.FORBIDDEN))
        );
        logger.info("shouldNotQueryDocumentWhenUnauthorized(): classificationLevel[{}]", classificationLevel);
    }
}