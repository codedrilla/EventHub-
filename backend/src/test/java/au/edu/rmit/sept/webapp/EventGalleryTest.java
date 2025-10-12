package au.edu.rmit.sept.webapp;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.annotation.Rollback;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Rollback
class EventGalleryTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbc;

    @BeforeEach
    void cleanImages() {
        jdbc.update("DELETE FROM Images");
    }

    @Test
    void shouldUploadEventImageSuccessfully() throws Exception {
        // Insert dummy event
        String eventName = "Test Event " + System.currentTimeMillis();
        jdbc.update(
                "INSERT INTO Events (\"Event_Name\", \"Event_StartDateTime\", \"Event_EndDateTime\", \"Event_OrganiserID\") VALUES (?, ?, ?, ?)",
                eventName, 1700000000, 1700003600, 1);
        int eventId = jdbc.queryForObject("SELECT \"Event_ID\" FROM Events WHERE \"Event_Name\" = ?", Integer.class,
                eventName);

        // Create mock image file
        MockMultipartFile mockFile = new MockMultipartFile(
                "Event_Image",
                "test.jpg",
                MediaType.IMAGE_JPEG_VALUE,
                "fake-image-data".getBytes());

        // Perform upload
        mockMvc.perform(multipart("/api/event/gallery/upload")
                .file(mockFile)
                .param("Event_ID", String.valueOf(eventId)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value("Image uploaded successfully"));
    }

    @Test
    void shouldReturnImageIDsForEvent() throws Exception {
        // Create event
        String eventName = "Gallery IDs " + System.currentTimeMillis();
        jdbc.update(
                "INSERT INTO Events (\"Event_Name\", \"Event_StartDateTime\", \"Event_EndDateTime\", \"Event_OrganiserID\") VALUES (?, ?, ?, ?)",
                eventName, 1700000000, 1700003600, 1);
        int eventId = jdbc.queryForObject("SELECT \"Event_ID\" FROM Events WHERE \"Event_Name\" = ?", Integer.class,
                eventName);

        // Insert fake image using the column name that repository expects
        // ("Image_ID")
        jdbc.update("INSERT INTO Images (\"Image_ID\", \"Image_Event\", \"Image_Binary\") VALUES (?, ?, ?)",
                999, eventId, "fake-binary".getBytes());

        // GET /api/event/gallery/images/{id}
        mockMvc.perform(get("/api/event/gallery/images/" + eventId))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$[0]").value(999));
    }

    @Test
    void shouldReturnImageData() throws Exception {
        // Create event
        String eventName = "Gallery Data " + System.currentTimeMillis();
        jdbc.update(
                "INSERT INTO Events (\"Event_Name\", \"Event_StartDateTime\", \"Event_EndDateTime\", \"Event_OrganiserID\") VALUES (?, ?, ?, ?)",
                eventName, 1700000000, 1700003600, 1);
        int eventId = jdbc.queryForObject("SELECT \"Event_ID\" FROM Events WHERE \"Event_Name\" = ?", Integer.class,
                eventName);

        // Insert fake image with ID = 1000 to match repository expectations
        jdbc.update("INSERT INTO Images (\"Image_ID\", \"Image_Event\", \"Image_Binary\") VALUES (?, ?, ?)",
                1000, eventId, "binary-image-content".getBytes());

        // GET /api/images/{id}
        mockMvc.perform(get("/api/images/1000"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG));
    }

    @Test
    void shouldReturnNotFoundForMissingImage() throws Exception {
        mockMvc.perform(get("/api/images/99999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("NO IMAGE FOUND WITH THE GIVEN ID"));
    }
}
