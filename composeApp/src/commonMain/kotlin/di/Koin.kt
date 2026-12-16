package com.vrcn.app.di

import com.vrcn.app.di.modules.networkModule
import com.vrcn.app.di.modules.presentationModule
import com.vrcn.app.di.modules.serviceModule
import com.vrcn.app.di.modules.storageModule


val commonModules = listOf(presentationModule, serviceModule, storageModule, networkModule)

