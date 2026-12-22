package edu.sst.peertutoringexchange;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fasterxml.jackson.databind.ObjectMapper;
import edu.sst.peertutoringexchange.repository.TutorProfileRepository;
import edu.sst.peertutoringexchange.repository.TutoringOfferRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

@SpringBootTest
@AutoConfigureMockMvc
class PeerTutoringExchangeApiTest {

    private static final String ASHA = """
            {"name":"Asha Rao","email":"asha@example.test",
             "bio":"Teaches Java to beginners","subjectTags":["java"]}
            """;

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    private TutorProfileRepository profileRepository;
    @Autowired
    private TutoringOfferRepository offerRepository;

    @BeforeEach
    void cleanDatabase() {
        offerRepository.deleteAll();
        profileRepository.deleteAll();
    }

    @Test
    void profileCanBeCreatedReadSearchedReplacedAndPatched() throws Exception {
        long id = create("/api/profiles", ASHA);

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/profiles/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("asha@example.test"));
        mockMvc.perform(get("/api/profiles/search").param("tag", "JaVa"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(json(put("/api/profiles/" + id), """
                        {"name":"Asha R","email":"asha@example.test",
                         "bio":"Java mentor","subjectTags":["Java","Spring","java"]}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.subjectTags", contains("java", "spring")));

        mockMvc.perform(json(patch("/api/profiles/" + id), "{\"bio\":\"Updated\",\"name\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bio").value("Updated"))
                .andExpect(jsonPath("$.name").value("Asha R"))
                .andExpect(jsonPath("$.email").value("asha@example.test"))
                .andExpect(jsonPath("$.subjectTags", contains("java", "spring")));
    }

    @Test
    void offerCanBeCreatedReadSearchedReplacedAndPatched() throws Exception {
        long owner = create("/api/profiles", ASHA);
        long id = create("/api/listings", offer(owner));

        mockMvc.perform(get("/api/listings"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/listings/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.ownerId").value(owner));
        mockMvc.perform(get("/api/listings/search").param("tag", "COLLECTIONS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mockMvc.perform(get("/api/listings/by-owner/" + owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));

        mockMvc.perform(json(put("/api/listings/" + id), """
                        {"title":"Streams","description":"Intermediate streams practice",
                         "topicTags":["streams"],"ownerId":%d}
                        """.formatted(owner)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.topicTags", contains("streams")));

        mockMvc.perform(json(patch("/api/listings/" + id), "{\"title\":\"Java streams\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Java streams"))
                .andExpect(jsonPath("$.description").value("Intermediate streams practice"))
                .andExpect(jsonPath("$.topicTags", contains("streams")))
                .andExpect(jsonPath("$.ownerId").value(owner));
    }

    @Test
    void searchesWithoutExactMatchReturnEmptyArrays() throws Exception {
        long owner = create("/api/profiles", ASHA);
        create("/api/listings", offer(owner));

        for (String tag : new String[] {"jav", "javascript", "jàva"}) {
            mockMvc.perform(get("/api/profiles/search").param("tag", tag))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }
        mockMvc.perform(get("/api/listings/search").param("tag", "collect"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void duplicateEmailsAreRejectedIgnoringCase() throws Exception {
        create("/api/profiles", ASHA);
        String upperCase = ASHA.replace("asha@example.test", "ASHA@Example.Test");
        mockMvc.perform(json(post("/api/profiles"), upperCase)).andExpect(status().isConflict());

        long other = create("/api/profiles", ASHA.replace("asha@", "ravi@"));
        mockMvc.perform(json(patch("/api/profiles/" + other), "{\"email\":\"Asha@example.test\"}"))
                .andExpect(status().isConflict());
        mockMvc.perform(json(put("/api/profiles/" + other), ASHA))
                .andExpect(status().isConflict());
    }

    @Test
    void missingRecordsAndOwnersGive404() throws Exception {
        mockMvc.perform(get("/api/profiles/999999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/999999")).andExpect(status().isNotFound());
        mockMvc.perform(get("/api/listings/by-owner/999999")).andExpect(status().isNotFound());
        mockMvc.perform(json(post("/api/listings"), offer(999999))).andExpect(status().isNotFound());

        long owner = create("/api/profiles", ASHA);
        mockMvc.perform(get("/api/listings/by-owner/" + owner))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
        long id = create("/api/listings", offer(owner));
        mockMvc.perform(json(patch("/api/listings/" + id), "{\"ownerId\":999999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void invalidInputGives400() throws Exception {
        mockMvc.perform(json(post("/api/profiles"), "{}")).andExpect(status().isBadRequest());
        mockMvc.perform(json(post("/api/listings"), "{}")).andExpect(status().isBadRequest());
        mockMvc.perform(json(post("/api/profiles"), ASHA.replace("asha@example.test", "wrong")))
                .andExpect(status().isBadRequest());
        mockMvc.perform(json(post("/api/profiles"), "not json")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/abc")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/search")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/profiles/search").param("tag", " "))
                .andExpect(status().isBadRequest());

        long id = create("/api/profiles", ASHA);
        mockMvc.perform(json(patch("/api/profiles/" + id), "{\"name\":\"  \"}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(json(patch("/api/profiles/" + id), "{\"subjectTags\":[]}"))
                .andExpect(status().isBadRequest());
        mockMvc.perform(json(put("/api/profiles/" + id), "{\"name\":\"Only a name\"}"))
                .andExpect(status().isBadRequest());
    }

    private static String offer(long ownerId) {
        return """
                {"title":"Java collections practice",
                 "description":"Beginner exercises on lists and maps",
                 "topicTags":["collections"],"ownerId":%d}
                """.formatted(ownerId);
    }

    private static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder builder,
                                                      String body) {
        return builder.contentType(MediaType.APPLICATION_JSON).content(body);
    }

    /** POSTs a record, checks for 201 and returns the generated ID. */
    private long create(String url, String body) throws Exception {
        String response = mockMvc.perform(json(post(url), body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return objectMapper.readTree(response).get("id").asLong();
    }
}
