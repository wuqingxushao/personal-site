package com.personalsite.service.weather;



import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;



import static org.assertj.core.api.Assertions.assertThat;



class ReverseGeocodingClientTest {



    private static final ObjectMapper MAPPER = new ObjectMapper();



    @Test

    void formatBigDataCloudBuildsChinesePlaceLabel() throws Exception {

        String json = """

                {

                  "city": "济宁市",

                  "locality": "嘉祥县",

                  "principalSubdivision": "山东省",

                  "countryCode": "CN"

                }

                """;

        String label = ReverseGeocodingClient.formatBigDataCloud(MAPPER.readTree(json));

        assertThat(label).isEqualTo("嘉祥县 · 济宁市 · 山东");

    }



    @Test

    void formatBigDataCloudConvertsTraditionalCharacters() throws Exception {

        String json = """

                {

                  "city": "濟寧市",

                  "locality": "嘉祥縣",

                  "principalSubdivision": "山東省",

                  "countryCode": "CN"

                }

                """;

        String label = ReverseGeocodingClient.formatBigDataCloud(MAPPER.readTree(json));

        assertThat(label).isEqualTo("嘉祥县 · 济宁市 · 山东");

    }



    @Test

    void formatNominatimUsesAddressFields() throws Exception {

        String json = """

                {

                  "address": {

                    "city": "北京市",

                    "state": "北京市",

                    "country_code": "cn"

                  }

                }

                """;

        String label = ReverseGeocodingClient.formatNominatim(MAPPER.readTree(json));

        assertThat(label).isEqualTo("北京市 · 北京");

    }

}


