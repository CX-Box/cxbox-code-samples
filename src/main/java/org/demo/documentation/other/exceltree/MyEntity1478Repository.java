package org.demo.documentation.other.exceltree;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MyEntity1478Repository extends JpaRepository<MyEntity1478, Long>, JpaSpecificationExecutor<MyEntity1478> {

}
