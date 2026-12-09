package com.etologic.pointscorer.app.main.base

import androidx.fragment.app.Fragment
import com.etologic.pointscorer.app.main.activity.MainActivityViewModel
import org.koin.androidx.viewmodel.ext.android.activityViewModel

abstract class BaseMainFragment : Fragment() {

    protected val activityViewModel: MainActivityViewModel by activityViewModel()
}
