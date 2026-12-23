package github.tornaco.android.thanos.core.audio;

import android.os.Parcel;
import android.os.Parcelable;

import github.tornaco.android.thanos.core.annotation.Keep;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

/**
 * A snapshot of an audio playback session started by an app.
 */
@Builder
@ToString
@Getter
@Setter
@AllArgsConstructor
@EqualsAndHashCode(of = {"pkgName", "startWhen", "uid"})
@Keep
public final class AudioRecord implements Parcelable {

    private final long id;
    private final String pkgName;
    private final int uid;
    private final long startWhen;
    private final long endWhen;
    private final int usage;
    private final int playerType;

    private AudioRecord(Parcel in) {
        id = in.readLong();
        pkgName = in.readString();
        uid = in.readInt();
        startWhen = in.readLong();
        endWhen = in.readLong();
        usage = in.readInt();
        playerType = in.readInt();
    }

    public static final Creator<AudioRecord> CREATOR = new Creator<AudioRecord>() {
        @Override
        public AudioRecord createFromParcel(Parcel in) {
            return new AudioRecord(in);
        }

        @Override
        public AudioRecord[] newArray(int size) {
            return new AudioRecord[size];
        }
    };

    @Override
    public int describeContents() {
        return 0;
    }

    @Override
    public void writeToParcel(Parcel parcel, int i) {
        parcel.writeLong(id);
        parcel.writeString(pkgName);
        parcel.writeInt(uid);
        parcel.writeLong(startWhen);
        parcel.writeLong(endWhen);
        parcel.writeInt(usage);
        parcel.writeInt(playerType);
    }

    public boolean isOngoing() {
        return endWhen <= 0;
    }
}
