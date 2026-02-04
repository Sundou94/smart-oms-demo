import { useEffect, useState } from 'react';

type StatusState = {
  data: unknown | null;
  loading: boolean;
  error: string | null;
};

const StatusPage = () => {
  const [state, setState] = useState<StatusState>({
    data: null,
    loading: true,
    error: null
  });
  const [refreshTick, setRefreshTick] = useState(0);

  useEffect(() => {
    let active = true;

    const fetchStatus = async () => {
      setState({ data: null, loading: true, error: null });
      try {
        const response = await fetch('/api/status');
        if (!response.ok) {
          throw new Error(`Status 조회 실패: ${response.status}`);
        }
        const payload = await response.json();
        if (active) {
          setState({ data: payload, loading: false, error: null });
        }
      } catch (error) {
        if (active) {
          const message = error instanceof Error ? error.message : '알 수 없는 오류';
          setState({ data: null, loading: false, error: message });
        }
      }
    };

    fetchStatus();

    return () => {
      active = false;
    };
  }, [refreshTick]);

  return (
    <section className="panel">
      <header className="panel__header">
        <div>
          <h2>상태 조회</h2>
          <p>GET /api/status</p>
        </div>
        <button
          className="button"
          type="button"
          onClick={() => setRefreshTick((tick) => tick + 1)}
        >
          새로고침
        </button>
      </header>

      {state.loading && <p className="muted">데이터를 불러오는 중...</p>}

      {state.error && (
        <div className="alert">
          <strong>오류</strong>
          <span>{state.error}</span>
        </div>
      )}

      {state.data && (
        <pre className="code-block">{JSON.stringify(state.data, null, 2)}</pre>
      )}
    </section>
  );
};

export default StatusPage;
