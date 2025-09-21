//import androidx.lifecycle.viewModelScope
//import com.np.androidservice.business.features.count_down_timer.service.CountDownTimerService
//import com.np.androidservice.core.common.services.ServiceConnectionHandler
//import com.np.androidservice.core.common.services.base.AbstractBoundService
//import com.np.androidservice.core.common.ui.viewmodel.base.AbstractBaseViewModel
//import dagger.hilt.android.lifecycle.HiltViewModel
//import kotlinx.coroutines.ExperimentalCoroutinesApi
//import kotlinx.coroutines.flow.MutableSharedFlow
//import kotlinx.coroutines.flow.MutableStateFlow
//import kotlinx.coroutines.flow.SharingStarted
//import kotlinx.coroutines.flow.StateFlow
//import kotlinx.coroutines.flow.asStateFlow
//import kotlinx.coroutines.flow.filterNotNull
//import kotlinx.coroutines.flow.flatMapLatest
//import kotlinx.coroutines.flow.map
//import kotlinx.coroutines.flow.stateIn
//import kotlinx.coroutines.launch
//import javax.inject.Inject
//
//@OptIn(ExperimentalCoroutinesApi::class)
//@HiltViewModel
//class CountDownTimerViewModelTmp @Inject constructor(
//    serviceConnectionHandler: ServiceConnectionHandler<AbstractBoundService<CountDownTimerService>.LocalBinder>
//): AbstractBaseViewModel() {
//
//    private val _uiState = MutableStateFlow(0)
//    val uiState = _uiState.asStateFlow()
//
//    private val _actions = MutableSharedFlow<State>(replay = 1)
//    val actions = _actions.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), State.Stop)
//
//    private val service: StateFlow<CountDownTimerService?> =
//        serviceConnectionHandler.binderState
//            .map { binder -> binder?.getService() }
//            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
//
//    private val _timer: StateFlow<Int> =
//        service
//            .filterNotNull()
//            .flatMapLatest { service -> service.timer }
//            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
//
//    init {
//        _actions.tryEmit(State.Stop)
//        viewModelScope.launch {
//            _timer.collect { tick ->
//                _uiState.value = tick
//            }
//        }
//    }
//
//    fun increaseLimit() {
//        _actions.run {
//            tryEmit(State.Increase((_uiState.value ?: replayCache.last().limit) + 5))
//            if (service.value?.isRunning?.value == true) {
//                _uiState.value = replayCache.last().limit
//            } else {
//                start()
//            }
//        }
//    }
//
//    fun start() {
//        _actions.run {
//            tryEmit(State.Start(replayCache.last().limit))
//        }
//    }
//
//    fun stop() {
//        _actions.run {
//            tryEmit(State.Stop)
//            _uiState.value = 0
//        }
//    }
//
//    sealed class State(open val limit: Int) {
//        data class Increase(override val limit: Int): State(limit)
//        data class Start(override val limit: Int): State(limit)
//        data object Stop: State(5)
//    }
//}