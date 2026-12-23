package github.tornaco.android.thanos.core.audio;

import github.tornaco.android.thanos.core.pm.Pkg;
import github.tornaco.android.thanos.core.audio.AudioRecord;

interface IAudioManager {
    boolean hasAudioFocus(in Pkg pkg);

    List<AudioRecord> getAudioRecordsByPage(int offset, int limit, String keyword, String pkgName);
    int getAudioRecordCount();
    List<String> getAudioRecordPackages();
    void clearAudioRecords();
    boolean isAudioRecordEnabled();
    void setAudioRecordEnabled(boolean enabled);
}
