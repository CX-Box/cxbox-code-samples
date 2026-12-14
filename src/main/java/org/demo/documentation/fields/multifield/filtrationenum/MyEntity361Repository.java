package org.demo.documentation.fields.multifield.filtrationenum;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MyEntity361Repository extends JpaRepository<MyEntity361, Long>, JpaSpecificationExecutor<MyEntity361> {

}