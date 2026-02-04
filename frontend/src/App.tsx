import { NavLink, Route, Routes } from 'react-router-dom';
import LogsPage from './routes/LogsPage';
import StatusPage from './routes/StatusPage';

const App = () => {
  return (
    <div className="app">
      <header className="app__header">
        <div>
          <p className="app__eyebrow">Smart OMS Demo</p>
          <h1 className="app__title">Local Operations Console</h1>
        </div>
        <nav className="app__nav">
          <NavLink to="/" end>
            상태 조회
          </NavLink>
          <NavLink to="/logs">로그 스트림</NavLink>
        </nav>
      </header>

      <main className="app__content">
        <Routes>
          <Route path="/" element={<StatusPage />} />
          <Route path="/logs" element={<LogsPage />} />
        </Routes>
      </main>
    </div>
  );
};

export default App;
