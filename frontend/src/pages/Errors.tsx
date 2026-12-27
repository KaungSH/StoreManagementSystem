import { Component, type ErrorInfo, type ReactNode } from "react";
import { Link } from "react-router-dom";

type ErrorPageProps = {
  code: 403 | 404 | 500;
  title: string;
  message: string;
};

function ErrorPage({ code, title, message }: ErrorPageProps) {
  return (
    <main className="container min-vh-100 d-flex align-items-center justify-content-center py-5">
      <section className="text-center" style={{ maxWidth: 520 }}>
        <div className="display-1 fw-bold text-primary">{code}</div>
        <h1 className="h3 mb-3">{title}</h1>
        <p className="text-secondary mb-4">{message}</p>
        <Link to="/home" className="btn btn-primary">Back to home</Link>
      </section>
    </main>
  );
}

export function ForbiddenPage() {
  return <ErrorPage code={403} title="Access denied" message="You do not have permission to view this page." />;
}

export function NotFoundPage() {
  return <ErrorPage code={404} title="Page not found" message="The page you are looking for does not exist or may have moved." />;
}

export function ServerErrorPage() {
  return <ErrorPage code={500} title="Something went wrong" message="An unexpected error occurred. Please try again later." />;
}

type BoundaryState = { hasError: boolean };

export class AppErrorBoundary extends Component<{ children: ReactNode }, BoundaryState> {
  state: BoundaryState = { hasError: false };

  static getDerivedStateFromError(): BoundaryState {
    return { hasError: true };
  }

  componentDidCatch(error: Error, info: ErrorInfo) {
    // Keep the details in the browser console; never render them to end users.
    console.error("Application rendering error:", error, info);
  }

  render() {
    return this.state.hasError ? <ServerErrorPage /> : this.props.children;
  }
}
