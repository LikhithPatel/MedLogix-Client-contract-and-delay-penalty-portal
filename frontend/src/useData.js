import { useEffect, useState } from 'react';

// Loads data from the API and reloads whenever `refreshKey` changes.
export function useData(fetcher, refreshKey) {
  const [data, setData] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    let cancelled = false;
    setError('');
    fetcher()
      .then((result) => !cancelled && setData(result))
      .catch((e) => !cancelled && setError(e.message));
    return () => {
      cancelled = true;
    };
  }, [refreshKey]); // eslint-disable-line react-hooks/exhaustive-deps

  return { data, error };
}
