package com.minju.widgetbloom.feature.generate

import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import org.orbitmvi.orbit.ContainerHost
import org.orbitmvi.orbit.viewmodel.container

@HiltViewModel
class GenerateViewModel
@Inject
constructor() :
    ViewModel(),
    ContainerHost<GenerateState, GenerateSideEffect> {
    override val container = container<GenerateState, GenerateSideEffect>(GenerateState())
}
