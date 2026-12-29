package com.mentorly.bankagent.mapper;

import java.util.List;

import com.mentorly.bankagent.dto.AccountResponse;
import com.mentorly.bankagent.entity.Account;
import com.mentorly.bankagent.entity.Movement;
import org.mapstruct.Mapper;

@Mapper(uses = MovementMapper.class)
public interface AccountMapper {

    AccountResponse toResponse(Account account, List<Movement> movements);
}
