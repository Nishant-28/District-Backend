package com.nishant.ticketing_backend.catalog.common.dto.response;

import com.nishant.ticketing_backend.catalog.user.model.City;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CityResponse {
    private List<City> cities;
}

