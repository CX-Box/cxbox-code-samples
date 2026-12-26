package org.demo.documentation.fields.input.validationannotation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MyEntity980Repository extends JpaRepository<MyEntity980, Long>, JpaSpecificationExecutor<MyEntity980> {

}