package com.tailormade.tailor.utils;

import com.tailormade.tailor.data.constants.MannequinPose;

public class MannequinService {
    public static MannequinPose getPoseById(int id) {
        MannequinPose[] values = MannequinPose.values();
        return values[id];
    }
}
