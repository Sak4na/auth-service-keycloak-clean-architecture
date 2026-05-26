package com.example.auth_service.infrastructure.persistence.mapper;


import com.example.auth_service.domain.entity.User;
import com.example.auth_service.infrastructure.persistence.entity.UserJpaEntity;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserMapper INSTANCE = Mappers.getMapper(UserMapper.class);

    User toDomain(UserJpaEntity jpaEntity);
    UserJpaEntity toJpaEntity(User domain);

}
