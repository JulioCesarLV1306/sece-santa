package com.pj.persistence.service;

import com.pj.persistence.entity.Variable;

public interface IVariableService {

    Variable findByVariable_name(String variable_name);
}
