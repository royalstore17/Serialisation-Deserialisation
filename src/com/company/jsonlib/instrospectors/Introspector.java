package com.company.jsonlib.instrospectors;

import com.company.jsonlib.fields.FieldInfo;

import java.util.List;

public class Introspector  {
    protected Class<?> dtoType;
    protected List<FieldInfo> simpleFiels;
    protected List<FieldInfo> objectFields;
    protected List<FieldInfo> collectionFields;
}
