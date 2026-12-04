import { createRoot } from 'react-dom/client'
import App from './App.tsx'
import './index.css'
import { EDIT_MODE } from './lib/site/content'
import { startEditBridge } from './lib/site/editBridge'

if (EDIT_MODE) startEditBridge()

createRoot(document.getElementById("root")!).render(<App />);
