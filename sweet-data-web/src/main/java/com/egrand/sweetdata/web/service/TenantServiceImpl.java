package com.egrand.sweetdata.web.service;

import com.egrand.sweetapi.core.TenantService;
import com.egrand.sweetdata.core.context.TenantContextHolder;
import org.springframework.stereotype.Component;

@Component
public class TenantServiceImpl implements TenantService {

    @Override
    public String getTenant() {
        return TenantContextHolder.getTenant();
    }

    @Override
    public void setTenant(String tenant) {
        TenantContextHolder.setTenant(tenant);
    }

    @Override
    public void clear() {
        TenantContextHolder.clear();
    }
}
