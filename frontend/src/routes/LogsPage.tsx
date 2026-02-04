import { useEffect, useRef, useState } from 'react';

type LogEntry = {
  id: number;
  message: string;
  receivedAt: string;
};

const LogsPage = () => {
  const [logs, setLogs] = useState<LogEntry[]>([]);
  const [status, setStatus] = useState('연결 대기');
  const nextId = useRef(1);

  useEffect(() => {
    const eventSource = new EventSource('/api/stream/logs');

    setStatus('연결 중');

    eventSource.onopen = () => {
      setStatus('연결됨');
    };

    eventSource.onmessage = (event) => {
      const entry: LogEntry = {
        id: nextId.current++,
        message: event.data,
        receivedAt: new Date().toLocaleTimeString('ko-KR')
      };
      setLogs((prev) => [entry, ...prev].slice(0, 200));
    };

    eventSource.onerror = () => {
      setStatus('연결 오류');
      eventSource.close();
    };

    return () => {
      eventSource.close();
      setStatus('연결 종료');
    };
  }, []);

  return (
    <section className="panel">
      <header className="panel__header">
        <div>
          <h2>로그 스트림</h2>
          <p>GET /api/stream/logs</p>
        </div>
        <span className="pill">{status}</span>
      </header>

      {logs.length === 0 ? (
        <p className="muted">아직 수신된 로그가 없습니다.</p>
      ) : (
        <ul className="log-list">
          {logs.map((log) => (
            <li key={log.id} className="log-item">
              <div className="log-item__meta">{log.receivedAt}</div>
              <div className="log-item__message">{log.message}</div>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
};

export default LogsPage;
