import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { Provider } from 'react-redux'
import { BrowserRouter } from 'react-router-dom'
import { store } from './store/store'
import App from './App'
import './index.css'

createRoot(document.getElementById('root')).render(
  <StrictMode>   {/*StrictMode is used to check for potential problems in the code*/}
    <Provider store={store}>   {/*Provider is used to give redux(store) accessibility to all components  without passing it as a prop to each component.*/}
      <BrowserRouter>   {/*Browser router is used to provide routing to the app*/}
        <App />
      </BrowserRouter>
    </Provider>
  </StrictMode>,
)
