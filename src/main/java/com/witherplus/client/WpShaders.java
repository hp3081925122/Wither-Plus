package com.witherplus.client;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.witherplus.WitherPlus;
import java.util.Optional;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.client.renderer.RenderPipelines;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

public final class WpShaders {
    public static final int SCREEN = 8;
    private static final BindGroupLayout WP_UNIFORMS = BindGroupLayout.builder()
        .withUniform("WpUniforms", UniformType.UNIFORM_BUFFER)
        .build();
    private static final RenderPipeline[] PIPELINES = new RenderPipeline[9];
    static {
        String[] fragments = {"flame", "flame", "flame", "ground", "ground", "sphere", "sphere", "block", "screen"};
        for (int i = 0; i < PIPELINES.length; i++) {
            boolean screen = i == SCREEN;
            boolean normal = i == 5 || i == 6;
            boolean additive = i < Draw.Material.values().length && Draw.Material.values()[i].additive;
            // 26.3 RenderPearl + Reverse-Z 深度缓冲：保留 BLOCK 管线 (i == 7) 写入深度并使用 GREATER_THAN_OR_EQUAL
            var builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
                .withBindGroupLayout(BindGroupLayouts.PROJECTION)
                .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
                .withLocation(WitherPlus.id("pipeline/wp_" + i))
                .withVertexShader(WitherPlus.id("core/wp_" + (screen ? "screen" : normal ? "normal" : "tex")))
                .withFragmentShader(WitherPlus.id("core/wp_" + fragments[i]))
                .withVertexBinding(0, screen ? DefaultVertexFormat.POSITION_TEX : normal ? DefaultVertexFormat.POSITION_TEX_COLOR_NORMAL : DefaultVertexFormat.POSITION_TEX_COLOR)
                .withPrimitiveTopology(PrimitiveTopology.QUADS)
                .withBindGroupLayout(WP_UNIFORMS)
                .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
                .withDepthStencilState(screen ? Optional.empty() : Optional.of(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, i == 7)))
                .withColorTargetState(screen ? ColorTargetState.DEFAULT : new ColorTargetState(additive ? BlendFunction.LIGHTNING : BlendFunction.TRANSLUCENT))
                .withCull(false);
            PIPELINES[i] = builder.build();
        }
    }
    private WpShaders() {}
    public static void register(RegisterRenderPipelinesEvent event) {
        for (var pipeline : PIPELINES) event.registerPipeline(pipeline);
        WitherPlus.LOGGER.info("Registered {} Wither Plus render pipelines", PIPELINES.length);
    }
    public static RenderPipeline pipeline(int index) { return PIPELINES[index]; }
}
