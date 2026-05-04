package com.zq.renovation.common.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum HouseType {

    APARTMENT("公寓"),
    VILLA("别墅"),
    LOFT("复式"),
    COMMERCIAL("商业");

    private final String description;
}
