package kp.resource.server.b.controllers;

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
import org.springframework.graphql.test.tester.GraphQlTester;
import org.springframework.graphql.test.tester.WebGraphQlTester;
import org.springframework.security.test.context.support.WithMockUser;

import java.lang.invoke.MethodHandles;

import static kp.resource.server.Constants.*;
import static kp.resource.server.b.controllers.TestConstants.FORBIDDEN_ERROR_CHECKER;
import static kp.resource.server.b.controllers.TestConstants.TEST_DOCUMENT;

/**
 * Tests for the {@link DocumentMutationController}.
 */
@SpringBootTest
@AutoConfigureHttpGraphQlTester
class DocumentMutationControllerTests {
    private static final Logger logger = LoggerFactory.getLogger(MethodHandles.lookup().lookupClass().getName());
    private final WebGraphQlTester webGraphQlTester;

    /**
     * Parameterized constructor.
     *
     * @param webGraphQlTester the {@link WebGraphQlTester} instance
     */
    DocumentMutationControllerTests(@Autowired WebGraphQlTester webGraphQlTester) {
        this.webGraphQlTester = webGraphQlTester;
    }

    /**
     * Verifies that a document is mutated with the official classification level.
     */
    @Test
    @WithMockUser(roles = LEVEL_OFFICIAL)
    @DisplayName("🟩 should mutate official document")
    void shouldMutateOfficialDocument() {
        mutateClassifiedDocument("mutateDocumentClassificationLevelOfficial");
        logger.info("shouldMutateOfficialDocument():");
    }

    /**
     * Verifies that a document is mutated with the restricted classification level.
     */
    @Test
    @WithMockUser(roles = LEVEL_RESTRICTED)
    @DisplayName("🟩 should mutate restricted document")
    void shouldMutateRestrictedDocument() {
        mutateClassifiedDocument("mutateDocumentClassificationLevelRestricted");
        logger.info("shouldMutateRestrictedDocument():");
    }

    /**
     * Verifies that a document is mutated with the confidential classification level.
     */
    @Test
    @WithMockUser(roles = LEVEL_CONFIDENTIAL)
    @DisplayName("🟩 should mutate confidential document")
    void shouldMutateConfidentialDocument() {
        mutateClassifiedDocument("mutateDocumentClassificationLevelConfidential");
        logger.info("shouldMutateConfidentialDocument():");
    }

    /**
     * Verifies that a document is mutated with the secret classification level.
     */
    @Test
    @WithMockUser(roles = LEVEL_SECRET)
    @DisplayName("🟩 should mutate secret document")
    void shouldMutateSecretDocument() {
        mutateClassifiedDocument("mutateDocumentClassificationLevelSecret");
        logger.info("shouldMutateSecretDocument():");
    }

    /**
     * Verifies that all documents are deleted.
     */
    @Test
    @WithMockUser(roles = LEVEL_SECRET)
    @DisplayName("🟩 should delete all documents")
    void shouldDeleteAllDocuments() {
        // GIVEN
        final String documentName = "deleteAllDocuments";
        final GraphQlTester.Request<?> request = webGraphQlTester.documentName(documentName);
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.path(documentName + ".success").entity(Boolean.class).isEqualTo(true);
        logger.info("shouldDeleteAllDocuments():");
    }

    /**
     * Ensures that restricted document mutation does not occur without the required
     * classification level.
     */
    @Test
    @WithMockUser(roles = LEVEL_OFFICIAL)
    @DisplayName("🟥 should not mutate restricted document with classification level official")
    void shouldNotMutateRestrictedDocumentWithClassificationLevelOfficial() {

        mutateClassifiedDocumentWithoutRequiredClassificationLevel(
                "mutateDocumentClassificationLevelRestricted");
        logger.info("shouldNotMutateRestrictedDocumentWithClassificationLevelOfficial():");
    }

    /**
     * Ensures that confidential document mutation does not occur without the
     * required classification level.
     */
    @Test
    @WithMockUser(roles = LEVEL_RESTRICTED)
    @DisplayName("🟥 should not mutate confidential document with classification level restricted")
    void shouldNotMutateConfidentialDocumentWithClassificationLevelRestricted() {

        mutateClassifiedDocumentWithoutRequiredClassificationLevel(
                "mutateDocumentClassificationLevelConfidential");
        logger.info("shouldNotMutateConfidentialDocumentWithClassificationLevelRestricted():");
    }

    /**
     * Ensures that secret document mutation does not occur without the required
     * classification level.
     */
    @Test
    @WithMockUser(roles = LEVEL_CONFIDENTIAL)
    @DisplayName("🟥 should not mutate secret document with classification level confidential")
    void shouldNotMutateSecretDocumentWithClassificationLevelConfidential() {

        mutateClassifiedDocumentWithoutRequiredClassificationLevel(
                "mutateDocumentClassificationLevelSecret");
        logger.info("shouldNotMutateSecretDocumentWithClassificationLevelConfidential():");
    }

    /**
     * Ensures that mutation does not occur when unauthorized.
     *
     * @param classificationLevel the classification level
     */
    @ParameterizedTest
    @CsvSource({"Official", "Restricted", "Confidential", "Secret"})
    @DisplayName("🟥 should not mutate document when unauthorized")
    void shouldNotMutateDocumentWhenUnauthorized(String classificationLevel) {
        // GIVEN
        final String documentName = "mutateDocumentClassificationLevel" + classificationLevel;
        final GraphQlTester.Request<?> request = webGraphQlTester.documentName(documentName)
                .variable("documentInput", TEST_DOCUMENT);
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.errors().satisfy(FORBIDDEN_ERROR_CHECKER);
        logger.info("shouldNotMutateDocumentWhenUnauthorized(): classificationLevel[{}]",
                classificationLevel);
    }

    /**
     * Verifies that a document is mutated with the correct classification level.
     *
     * @param documentName the document name
     */
    private void mutateClassifiedDocument(String documentName) {
        // GIVEN
        final GraphQlTester.Request<?> request = webGraphQlTester.documentName(documentName)
                .variable("documentInput", TEST_DOCUMENT);
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.path(documentName + ".success").entity(Boolean.class).isEqualTo(true);
        response.path(documentName + ".id").entity(String.class).isEqualTo("1");
    }

    /**
     * Ensures that mutation does not occur without the required classification
     * level.
     *
     * @param documentName the document name
     */
    private void mutateClassifiedDocumentWithoutRequiredClassificationLevel(String documentName) {
        // GIVEN
        final GraphQlTester.Request<?> request = webGraphQlTester.documentName(documentName)
                .variable("documentInput", TEST_DOCUMENT);
        // WHEN
        final GraphQlTester.Response response = request.execute();
        // THEN
        Assertions.assertThat(response).isNotNull();
        response.errors().satisfy(FORBIDDEN_ERROR_CHECKER);
    }
}