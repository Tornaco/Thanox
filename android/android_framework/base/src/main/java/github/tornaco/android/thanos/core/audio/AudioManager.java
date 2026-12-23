/*
 * (C) Copyright 2022 Thanox
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 *
 */

package github.tornaco.android.thanos.core.audio;

import java.util.List;

import github.tornaco.android.thanos.core.pm.Pkg;
import lombok.SneakyThrows;

public class AudioManager {
    private IAudioManager server;

    public AudioManager(IAudioManager server) {
        this.server = server;
    }

    @SneakyThrows
    public boolean hasAudioFocus(Pkg pkg) {
        return server.hasAudioFocus(pkg);
    }

    @SneakyThrows
    public boolean hasAudioFocus(String pkgName) {
        return server.hasAudioFocus(Pkg.currentUserPkg(pkgName));
    }

    @SneakyThrows
    public List<AudioRecord> getAudioRecordsByPage(int offset, int limit, String keyword, String pkgName) {
        return server.getAudioRecordsByPage(offset, limit, keyword, pkgName);
    }

    @SneakyThrows
    public List<AudioRecord> getAudioRecordsByPage(int offset, int limit) {
        return getAudioRecordsByPage(offset, limit, null, null);
    }

    @SneakyThrows
    public int getAudioRecordCount() {
        return server.getAudioRecordCount();
    }

    @SneakyThrows
    public List<String> getAudioRecordPackages() {
        return server.getAudioRecordPackages();
    }

    @SneakyThrows
    public void clearAudioRecords() {
        server.clearAudioRecords();
    }

    @SneakyThrows
    public boolean isAudioRecordEnabled() {
        return server.isAudioRecordEnabled();
    }

    @SneakyThrows
    public void setAudioRecordEnabled(boolean enabled) {
        server.setAudioRecordEnabled(enabled);
    }
}
