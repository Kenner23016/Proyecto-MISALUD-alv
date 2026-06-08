package io.github.kenner23016.misalud.util;

import android.net.Uri;
import android.widget.ImageView;

import io.github.kenner23016.misalud.R;

public final class AvatarUtils {
    public static final String AVATAR_1 = "avatar_1";
    public static final String AVATAR_2 = "avatar_2";
    public static final String AVATAR_3 = "avatar_3";
    public static final String AVATAR_4 = "avatar_4";
    public static final String AVATAR_5 = "avatar_5";
    public static final String PREFIX_URI = "uri:";

    private AvatarUtils() {}

    public static String defaultAvatar() {
        return AVATAR_1;
    }

    public static boolean isGalleryImage(String avatar) {
        return avatar != null && avatar.startsWith(PREFIX_URI);
    }

    public static String toUriValue(Uri uri) {
        return PREFIX_URI + uri.toString();
    }

    public static Uri toUri(String avatar) {
        if (!isGalleryImage(avatar)) return null;
        return Uri.parse(avatar.substring(PREFIX_URI.length()));
    }

    public static int getDrawableId(String avatar) {
        if (AVATAR_2.equals(avatar)) return R.drawable.ic_avatar_2;
        if (AVATAR_3.equals(avatar)) return R.drawable.ic_avatar_3;
        if (AVATAR_4.equals(avatar)) return R.drawable.ic_avatar_4;
        if (AVATAR_5.equals(avatar)) return R.drawable.ic_avatar_5;
        return R.drawable.ic_avatar_1;
    }

    public static void setAvatar(ImageView imageView, String avatar) {
        if (isGalleryImage(avatar)) {
            Uri uri = toUri(avatar);
            if (uri != null) {
                try {
                    imageView.setImageURI(uri);
                    return;
                } catch (Exception ignored) {
                    // Si Android no puede leer la imagen externa, se usa un avatar local.
                }
            }
        }
        imageView.setImageResource(getDrawableId(avatar));
    }

    public static String[] basicAvatars() {
        return new String[]{AVATAR_1, AVATAR_2, AVATAR_3, AVATAR_4, AVATAR_5};
    }
}
