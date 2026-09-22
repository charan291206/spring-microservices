package com.klu.repo;

import org.springframework.boot.autoconfigure.data.jpa.JpaRepositoriesAutoConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.support.SimpleJpaRepository;
import org.springframework.stereotype.Repository;

import com.klu.entity.User;

@Repository
public interface UserRepo  extends JpaRepository<User, Long>{
	User findByUsername(String username);
}
