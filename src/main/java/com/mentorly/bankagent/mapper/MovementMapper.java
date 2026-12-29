package com.mentorly.bankagent.mapper;

import java.util.List;

import com.mentorly.bankagent.dto.MovementResponse;
import com.mentorly.bankagent.entity.Movement;
import org.mapstruct.Mapper;

@Mapper
public interface MovementMapper {

    MovementResponse toResponse(Movement movement);

    List<MovementResponse> toResponses(List<Movement> movements);
}
