package app.morphe.extension.youtube.patches;

import android.app.Activity;
import android.graphics.RenderEffect;
import android.graphics.RuntimeShader;
import android.graphics.Shader;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewTreeObserver;
import android.widget.ImageButton;

import androidx.dynamicanimation.animation.DynamicAnimation;
import androidx.dynamicanimation.animation.SpringAnimation;
import androidx.dynamicanimation.animation.SpringForce;

import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;

@SuppressWarnings("unused")
public final class LiquidGlassPatch {

    private static final Map<View, Boolean> DONE =
            Collections.synchronizedMap(new WeakHashMap<>());

    private static final String AGSL =
        "uniform shader content;" +
        "uniform float2 size;" +
        "half4 main(float2 p) {" +
        "  float2 uv = (p / size) * 2.0 - 1.0;" +
        "  float r = dot(uv, uv);" +
        "  float2 q = uv * (1.0 - 0.18 * r);" +
        "  float2 src = (q * 0.5 + 0.5) * size;" +
        "  half4 c = content.eval(src);" +
        "  float rim = smoothstep(0.7, 1.0, r);" +
        "  return c + half4(rim * 0.25);" +
        "}";

    public static void install(Activity activity) {
        final View root = activity.getWindow().getDecorView();
        root.getViewTreeObserver().addOnGlobalLayoutListener(
            new ViewTreeObserver.OnGlobalLayoutListener() {
                @Override
                public void onGlobalLayout() {
                    walk(root);
                }
            });
    }

    private static void walk(View v) {
        if (v instanceof ImageButton || (v.isClickable() && v.getWidth() > 0 && v.getWidth() < 400)) {
            glassify(v);
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) walk(g.getChildAt(i));
        }
    }

    private static void glassify(final View v) {
        if (v.getWidth() == 0 || DONE.containsKey(v)) return;
        DONE.put(v, true);

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(999f);
        bg.setColor(0x33FFFFFF);
        bg.setStroke(2, 0x66FFFFFF);
        v.setBackground(bg);

        if (Build.VERSION.SDK_INT >= 33) {
            RuntimeShader shader = new RuntimeShader(AGSL);
            shader.setFloatUniform("size", v.getWidth(), v.getHeight());
            RenderEffect refract = RenderEffect.createRuntimeShaderEffect(shader, "content");
            RenderEffect blur = RenderEffect.createBlurEffect(1.5f, 1.5f, Shader.TileMode.CLAMP);
            v.setRenderEffect(RenderEffect.createChainEffect(refract, blur));
        }

        final SpringAnimation sx = spring(v, DynamicAnimation.SCALE_X);
        final SpringAnimation sy = spring(v, DynamicAnimation.SCALE_Y);
        v.setOnTouchListener((view, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    sx.animateToFinalPosition(1.18f);
                    sy.animateToFinalPosition(0.82f);
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    sx.animateToFinalPosition(1f);
                    sy.animateToFinalPosition(1f);
                    break;
            }
            return false;
        });
    }

    private static SpringAnimation spring(View v, DynamicAnimation.ViewProperty p) {
        SpringAnimation a = new SpringAnimation(v, p, 1f);
        a.getSpring().setStiffness(SpringForce.STIFFNESS_LOW);
        a.getSpring().setDampingRatio(SpringForce.DAMPING_RATIO_MEDIUM_BOUNCY);
        return a;
    }
}
