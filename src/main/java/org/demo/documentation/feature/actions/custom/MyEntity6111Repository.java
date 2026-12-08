package org.demo.documentation.feature.actions.custom;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MyEntity6111Repository extends JpaRepository<MyEntity6111, Long>, JpaSpecificationExecutor<MyEntity6111> {

}
