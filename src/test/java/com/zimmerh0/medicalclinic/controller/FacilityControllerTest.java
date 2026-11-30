package com.zimmerh0.medicalclinic.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.test.context.jdbc.SqlMergeMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@Sql("/sql/reset.sql")
@SqlMergeMode(SqlMergeMode.MergeMode.MERGE)
public class FacilityControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @Sql("/sql/facilities-21.sql")
    void getFacilities_NoParameters_DefaultPageReturned() throws Exception {
        //when + then
        mockMvc.perform(get("/api/facilities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(20))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(21))
                .andExpect(jsonPath("$.totalPages").value(2));
    }

    @Test
    @Sql("/sql/facilities-sorted.sql")
    void getFacilities_SecondPageRequested_CorrectFacilityAndMetadataReturned() throws Exception {
        //when + then
        mockMvc.perform(get("/api/facilities")
                        .param("page", "1")
                        .param("size", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(1))
                .andExpect(jsonPath("$.content[0].id").value(3))
                .andExpect(jsonPath("$.content[0].name").value("Beta"))
                .andExpect(jsonPath("$.content[0].city").value("Warsaw"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void getFacilities_FacilitiesMissing_EmptyPageReturned() throws Exception {
        //when + then
        mockMvc.perform(get("/api/facilities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(0))
                .andExpect(jsonPath("$.totalPages").value(0));
    }

    @Test
    @Sql("/sql/facilities-sorted.sql")
    void getFacilities_UnsortedFacilities_NamesSortedAscending() throws Exception {
        //when + then
        mockMvc.perform(get("/api/facilities"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3))
                .andExpect(jsonPath("$.content[0].name").value("Alpha"))
                .andExpect(jsonPath("$.content[1].name").value("Beta"))
                .andExpect(jsonPath("$.content[2].name").value("Gamma"));
    }

    @Test
    void getFacilities_NegativePage_ReturnsBadRequest() throws Exception {
        //when + then
        mockMvc.perform(get("/api/facilities").param("page", "-1"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getFacilities_ZeroSize_ReturnsBadRequest() throws Exception {
        //when + then
        mockMvc.perform(get("/api/facilities").param("size", "0"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getFacilities_SizeAboveLimit_ReturnsBadRequest() throws Exception {
        //when + then
        mockMvc.perform(get("/api/facilities").param("size", "101"))
                .andExpect(status().isBadRequest());
    }
}
