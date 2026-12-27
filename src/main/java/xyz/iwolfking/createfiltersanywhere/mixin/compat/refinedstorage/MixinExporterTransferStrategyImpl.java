package xyz.iwolfking.createfiltersanywhere.mixin.compat.refinedstorage;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.refinedmods.refinedstorage.api.network.impl.node.exporter.ExporterTransferStrategyImpl;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.root.RootStorageImpl;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import xyz.iwolfking.createfiltersanywhere.Config;
import xyz.iwolfking.createfiltersanywhere.api.core.CFAFilterSelector;

import java.util.ArrayList;
import java.util.Collection;
import java.util.function.BiFunction;

@Mixin(value = ExporterTransferStrategyImpl.class, remap = false)
public class MixinExporterTransferStrategyImpl {
    @WrapOperation(
            method = "transfer",
            at = @At(
                    value = "INVOKE",
                    target = "Ljava/util/function/BiFunction;apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"
            )
    )
    private Object wrapFilterExtraction(
            BiFunction<?, ?, ?> instance,
            Object rootStorage,
            Object resource,
            Operation<Object> original
    ) {
        if (Config.RS_COMPAT.get()) {
            if(rootStorage instanceof RootStorageImpl rootStorageImpl && resource instanceof ItemResource filterResource && CFAFilterSelector.isSupportedFilterStack(filterResource.item())) {
                Collection<ResourceAmount> resources = rootStorageImpl.getAll();
                Collection<ResourceKey> returnedKeys = new ArrayList<>();
                resources.forEach(resourceAmount -> {
                    if(resourceAmount.resource() instanceof ItemResource itemResource) {
                        if(CFAFilterSelector.doFilterTest(itemResource.toItemStack(), filterResource.toItemStack())) {
                            returnedKeys.add(itemResource);
                        }
                    }
                });

                return returnedKeys;
            }
        }

        return original.call(instance, rootStorage, resource);
    }
}