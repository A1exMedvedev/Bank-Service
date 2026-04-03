DO $$ BEGIN
    CREATE TYPE operationtype AS ENUM (
        'DEPOSIT',
        'WITHDRAW',
        'TRANSFER_OUT',
        'TRANSFER_IN'
    );
EXCEPTION
    WHEN duplicate_object THEN NULL;
END $$;
