package com.pj.persistence.service.impl;

import com.pj.persistence.entity.Variable;
import com.pj.persistence.repository.IVariableRepository;
import com.pj.persistence.service.IVariableService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class VariableImpl implements IVariableService {

    @Autowired
    private IVariableRepository repository;


    @Override
    public Variable findByVariable_name(String variable_name) {
        Variable variable = new Variable();
        try {
            variable = repository.findByVariable_name(variable_name);
        } catch (Exception e) {
            System.out.println(e);
        } finally {
            if (variable == null) {
                variable = new Variable();
            }
        }
        return variable;
    }
}
