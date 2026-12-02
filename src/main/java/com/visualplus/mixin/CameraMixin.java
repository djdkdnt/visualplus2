package com.visualplus.mixin;

import com.visualplus.config.VisualPlusConfig;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Camera.class)
public class CameraMixin {

	// 벽 충돌 계산을 유지하면서 거리만 확장
	@ModifyVariable(method = "clipToSpace", at = @At("HEAD"), argsOnly = true)
	private float visualplus$scaleDistance(float distance) {
		VisualPlusConfig c = VisualPlusConfig.get();
		if (!c.cameraEnabled || c.cameraThroughWalls) return distance;
		return distance * (c.cameraDistance / 4.0f);
	}

	// 벽 통과 옵션: 충돌 계산을 건너뛰고 설정 거리 그대로 사용
	@Inject(method = "clipToSpace", at = @At("HEAD"), cancellable = true)
	private void visualplus$noClip(float distance, CallbackInfoReturnable<Float> cir) {
		VisualPlusConfig c = VisualPlusConfig.get();
		if (c.cameraEnabled && c.cameraThroughWalls) {
			cir.setReturnValue(distance * (c.cameraDistance / 4.0f));
		}
	}
}
