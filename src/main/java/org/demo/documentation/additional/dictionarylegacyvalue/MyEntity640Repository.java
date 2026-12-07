package org.demo.documentation.additional.dictionarylegacyvalue;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface MyEntity640Repository extends JpaRepository<MyEntity640, Long>, JpaSpecificationExecutor<MyEntity640> {

}
