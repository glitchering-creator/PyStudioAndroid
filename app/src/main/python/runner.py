import io
import contextlib
import traceback

def run_code(source):
    """Execute a script and return stdout plus any traceback."""
    stdout = io.StringIO()
    stderr = io.StringIO()
    namespace = {"__name__": "__main__"}
    try:
        with contextlib.redirect_stdout(stdout), contextlib.redirect_stderr(stderr):
            exec(compile(source, "<editor>", "exec"), namespace, namespace)
    except BaseException:
        traceback.print_exc(file=stderr)
    result = stdout.getvalue()
    errors = stderr.getvalue()
    if errors:
        result += ("\\n" if result else "") + errors
    return result
