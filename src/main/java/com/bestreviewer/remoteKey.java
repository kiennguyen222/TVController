/**
 * Copyright 2020 by Samsung Electronics, Inc.,
 *
 * This software is the confidential and proprietary information
 * of Samsung Electronics, Inc. ("Confidential Information").  You
 * shall not disclose such Confidential Information and shall use
 * it only in accordance with the terms of the license agreement
 * you entered into with Samsung.
 */

package com.bestreviewer;

enum remoteKey {
    KEY_1("1"),
    KEY_OK("OK");

    final private String key;

    remoteKey(String key) {
        this.key = key;
    }

    public String toString() {
        return key;
    }
}
