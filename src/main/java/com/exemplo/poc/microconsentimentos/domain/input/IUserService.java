package com.exemplo.poc.microconsentimentos.domain.input;
import com.exemplo.poc.microconsentimentos.domain.dtos.UserDto;
import com.exemplo.poc.microconsentimentos.domain.exceptions.NegocioException;

public interface IUserService {
    UserDto getUserByIdentifier(String identifier) throws NegocioException;
}
