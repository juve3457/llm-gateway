package com.portfolio.llmgateway.exception

class DuplicateTenantNameException(val name: String) :
    RuntimeException("Tenant name '$name' already exists")
