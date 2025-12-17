    package com.pj.persistence.repository;

    import com.pj.persistence.entity.Variable;
    import org.springframework.data.jpa.repository.JpaRepository;
    import org.springframework.data.jpa.repository.Query;
    import org.springframework.data.repository.query.Param;
    import org.springframework.stereotype.Repository;

    @Repository
    public interface IVariableRepository extends JpaRepository<Variable, Integer> {

        @Query(value = "SELECT id_variable, variable_name, variable_value FROM Variable WHERE variable_name = :variable_name", nativeQuery = true)
        Variable findByVariable_name(@Param("variable_name") String variable_name);
    }
